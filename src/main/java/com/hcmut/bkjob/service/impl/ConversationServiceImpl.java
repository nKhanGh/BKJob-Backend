package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.ConversationDetailResponse;
import com.hcmut.bkjob.dto.response.ConversationResponse;
import com.hcmut.bkjob.dto.response.MessageResponse;
import com.hcmut.bkjob.entity.Conversation;
import com.hcmut.bkjob.entity.Message;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.ConversationRepository;
import com.hcmut.bkjob.repository.MessageRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.ConversationService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ConversationServiceImpl implements ConversationService {
    ConversationRepository conversationRepository;
    MessageRepository  messageRepository;
    UserService userService;
    UserRepository userRepository;

    @Override
    public List<ConversationResponse> getMyConversations() {
        UUID userId = userService.getMyInfo().getId();
        List<Conversation> conversations = conversationRepository.findByUserId(userId);
        log.info("getMyConversations: userId = {}, conversations = {}", userId, conversations.stream().map(con -> con.getId()).toList());
        return conversations.stream().filter(conv -> conv.getMessages() != null && !conv.getMessages().isEmpty() && (conv.getFUser() != null && conv.getSUser() != null )).map( conv -> {
            User otherUser = conv.getOtherUser(userId);
            Long unreadCount = messageRepository.countUnreadMessages(conv.getId(), userId);

            Message lastMsg = conv.getMessages().stream()
                    .max(Comparator.comparing(Message::getCreatedAt))
                    .orElse(null);

            String lastMessage = lastMsg == null ? "No messages yet" : lastMsg.getContent();
            boolean isYourLastMessage = lastMsg != null
                    && lastMsg.getSender().getId().equals(userId);

            return ConversationResponse.builder()
                    .id(conv.getId())
                    .otherUserId(otherUser.getId())
                    .otherUserName(otherUser.getRecruiter() != null ? otherUser.getRecruiter().getCompanyName() : otherUser.getJobSeeker().getFullName())
                    .otherUserAvatar(otherUser.getAvatarUrl())
                    .lastMessage(lastMessage)
                    .lastMessageAt(conv.getLastMessageAt())
                    .unreadCount(unreadCount)
                    .isYourLastMessage(isYourLastMessage)
                    .otherUserEmail(otherUser.getEmail())
                    .build();
        }).toList();
    }

    @Override
    public List<ConversationResponse> searchConversations(String keyword) {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        List<User> users = userRepository.searchUsers(keyword, email);
        log.info("searchConversations: users = {}, email = {}", users.size(), email);
        log.info("keyword = {}", keyword);
        if (users.isEmpty())
            return List.of();

        UUID currentUserId = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND))
                .getId();

        return users.stream().map(user -> {

            var optionalConv = conversationRepository.findByTwoUsers(currentUserId, user.getId());

            UUID conversationId = optionalConv.map(Conversation::getId).orElse(null);

            Message lastMsg = null;
            Long unreadCount = 0L;
            boolean isYourLastMessage = false;

            if (conversationId != null && optionalConv.get().getFUser() != null && optionalConv.get().getSUser() != null) {
                lastMsg = messageRepository.findLastMessage(conversationId);  // tối ưu
                unreadCount = messageRepository.countUnreadMessages(conversationId, currentUserId);
                isYourLastMessage = lastMsg != null &&
                        lastMsg.getSender().getId().equals(currentUserId);
            }

            return ConversationResponse.builder()
                    .id(conversationId)
                    .otherUserId(user.getId())
                    .otherUserName(user.getJobSeeker() != null
                            ? user.getJobSeeker().getFullName()
                            : user.getRecruiter().getCompanyName())
                    .otherUserAvatar(user.getAvatarUrl())
                    .otherUserEmail(user.getEmail())
                    .lastMessage(lastMsg != null ? lastMsg.getContent() : "Start new chat now!")
                    .unreadCount(unreadCount)
                    .isYourLastMessage(isYourLastMessage)
                    .build();

        }).toList();
    }

    @Override
    public ConversationDetailResponse getConversationDetail(UUID conversationId, Instant before, int size) {
        UUID userId = userService.getMyInfo().getId();
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));
        if (!conversation.containsUser(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }
        boolean hasMore = false;
        PageResponse<MessageResponse> pageResponse = getMessageInConversation(conversation, userId, before, size);
        if (!pageResponse.getItems().isEmpty()) {
            hasMore = messageRepository.existsOlderMessages(conversation.getId(), pageResponse.getItems().getLast().getCreatedAt());
        }
        return ConversationDetailResponse.builder()
                .id(conversation.getId())
                .messages(pageResponse)
                .hasMore(hasMore)
                .build();
    }

    @Override
    public ConversationDetailResponse getConversationWith(UUID receiverId, Instant before, int size ) {
        UUID senderId =  userService.getMyInfo().getId();
        User receiver = userRepository.findById(receiverId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Conversation conversation = conversationRepository.findByTwoUsers(senderId, receiverId).orElseGet(() -> {
            Conversation newConv = Conversation.builder()
                    .fUser(userRepository.findById(senderId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)))
                    .sUser(receiver)
                    .lastMessageAt(Instant.now())
                    .build();
            return conversationRepository.save(newConv);
        });
        boolean hasMore = false;
        PageResponse<MessageResponse> pageResponse = getMessageInConversation(conversation, senderId, before, size);
        if (!pageResponse.getItems().isEmpty()) {
            hasMore = messageRepository.existsOlderMessages(conversation.getId(), pageResponse.getItems().getLast().getCreatedAt());
        }
        return ConversationDetailResponse.builder()
                .id(conversation.getId())
                .messages(pageResponse)
                .hasMore(hasMore)
                .otherUserEmail(receiver.getEmail())
                .otherUserName(receiver.getJobSeeker() != null ?  receiver.getJobSeeker().getFullName() : receiver.getRecruiter().getCompanyName())
                .otherUserAvatar(receiver.getAvatarUrl())
                .otherUserId(receiver.getId())
                .build();
    }

    private PageResponse<MessageResponse> getMessageInConversation(Conversation conversation, UUID senderId, Instant before, int size) {
        before = before != null ? before : Instant.now();

        List<Message> messages = messageRepository.findMessagesBefore(conversation.getId(), before, size);

        List<MessageResponse> messageResponses = List.of();
        if (!messages.isEmpty()) {
            messageResponses = messages.stream().map(msg -> MessageResponse.builder()
                    .id(msg.getId())
                    .conversationId(msg.getConversation().getId())
                    .senderId(msg.getSender().getId())
                    .senderName(msg.getSender().getRecruiter() != null ? msg.getSender().getRecruiter().getCompanyName() : msg.getSender().getJobSeeker().getFullName())
                    .senderAvatar(msg.getSender().getAvatarUrl())
                    .content(msg.getContent())
                    .createdAt(msg.getCreatedAt())
                    .readAt(msg.getReadAt())
                    .isCurrentUser(msg.getSender().getId().equals(senderId))
                    .build()).toList();

        }
        return PageResponse.<MessageResponse>builder()
                .items(messageResponses)
                .size(messageResponses.size())
                .build();

    }

}
