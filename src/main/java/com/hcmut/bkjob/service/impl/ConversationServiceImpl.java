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
import com.hcmut.bkjob.service.ConversationService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationServiceImpl implements ConversationService {
    ConversationRepository conversationRepository;
    MessageRepository  messageRepository;
    UserService userService;

    @Override
    public List<ConversationResponse> getMyConversations() {
        UUID userId = userService.getMyInfo().getId();
        List<Conversation> conversations = conversationRepository.findByUserId(userId);

        return conversations.stream().map( conv -> {
            User otherUser = conv.getOtherUser(userId);
            Long unreadCount = messageRepository.countUnreadMessages(conv.getId(), userId);

            String lastMessage = conv.getMessages().isEmpty()
                    ? "No messages yet"
                    : conv.getMessages().getLast().getContent();

            return ConversationResponse.builder()
                    .id(conv.getId())
                    .otherUserId(otherUser.getId())
                    .otherUserName(otherUser.getRecruiter() != null ? otherUser.getRecruiter().getCompanyName() : otherUser.getJobSeeker().getFullName())
                    .otherUserAvatar(otherUser.getAvatarUrl())
                    .lastMessage(lastMessage)
                    .lastMessageAt(conv.getLastMessageAt())
                    .unreadCount(unreadCount)
                    .build();
        }).toList();
    }

    @Override
    public ConversationDetailResponse getConversationDetail(UUID conversationId, int page, int size) {
        UUID userId = userService.getMyInfo().getId();

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));

        if (!conversation.containsUser(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }

        User otherUser = conversation.getOtherUser(userId);

        Pageable pageable= PageRequest.of(page, size);
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable).getContent();

        List<MessageResponse> messageResponses = messages.stream().map(msg -> MessageResponse.builder()
                .id(msg.getId())
                .conversationId(msg.getConversation().getId())
                .senderId(msg.getSender().getId())
                .senderName(msg.getSender().getRecruiter() != null ? msg.getSender().getRecruiter().getCompanyName() : msg.getSender().getJobSeeker().getFullName())
                .senderAvatar(msg.getSender().getAvatarUrl())
                .content(msg.getContent())
                .createdAt(msg.getCreatedAt())
                .readAt(msg.getReadAt())
                .isCurrentUser(msg.getSender().getId().equals(userId))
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
                .messages(pageResponse)
                .build();
    }
}
