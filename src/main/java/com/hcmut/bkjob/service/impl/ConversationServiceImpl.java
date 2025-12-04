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
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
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
        return conversations.stream().map( conv -> {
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
                    .build();
        }).toList();
    }

    @Override
    public ConversationDetailResponse getConversationDetail(UUID conversationId, Instant before, int size) {
        UUID userId = userService.getMyInfo().getId();
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));
        log.info(conversation.getId().toString(), conversation.getMessages().stream().map(mes -> mes.getContent()).toList());
        if (!conversation.containsUser(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }


        return returnConversation(conversation, userId, before, size);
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
        return returnConversation(conversation, senderId, before, size);
    }

    private ConversationDetailResponse returnConversation(Conversation conversation, UUID senderId, Instant before, int size) {
        User otherUser = conversation.getOtherUser(senderId);
        before = before != null ? before : Instant.now();

        List<Message> messages = messageRepository.findMessagesBefore(conversation.getId(), before, size);
        boolean hasMore = messageRepository.existsOlderMessages(conversation.getId(), messages.getLast().getCreatedAt());

        List<MessageResponse> messageResponses = messages.stream().map(msg -> MessageResponse.builder()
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
        PageResponse<MessageResponse> pageResponse = PageResponse.<MessageResponse>builder()
                .items(messageResponses)
                .size(messageResponses.size())
                .build();
        return ConversationDetailResponse.builder()
                .id(conversation.getId())
                .otherUserId(otherUser.getId())
                .otherUserName(otherUser.getRecruiter() != null ? otherUser.getRecruiter().getCompanyName() : otherUser.getJobSeeker().getFullName())
                .otherUserAvatar(otherUser.getAvatarUrl())
                .otherUserEmail(otherUser.getEmail())
                .messages(pageResponse)
                .hasMore(hasMore)
                .build();
    }
}
