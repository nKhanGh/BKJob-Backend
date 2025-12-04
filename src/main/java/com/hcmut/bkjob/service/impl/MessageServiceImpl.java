package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.request.MessageSendRequest;
import com.hcmut.bkjob.dto.response.ConversationResponse;
import com.hcmut.bkjob.dto.response.MessageResponse;
import com.hcmut.bkjob.dto.webSocket.ReadReceiptEvent;
import com.hcmut.bkjob.dto.webSocket.UnreadCountEvent;
import com.hcmut.bkjob.entity.Conversation;
import com.hcmut.bkjob.entity.Message;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.ConversationRepository;
import com.hcmut.bkjob.repository.MessageRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.ConversationService;
import com.hcmut.bkjob.service.MessageService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class MessageServiceImpl implements MessageService {
    MessageRepository messageRepository;
    ConversationRepository conversationRepository;
    UserService userService;
    UserRepository userRepository;
    SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public MessageResponse sendMessage(MessageSendRequest request, User sender) {
        User receiver = userRepository.findByEmail(request.getReceiverEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Conversation conversation = conversationRepository.findByTwoUsers(sender.getId(), receiver.getId())
                .orElseGet(() -> {
                    Conversation newConv = Conversation.builder()
                            .fUser(sender)
                            .sUser(receiver)
                            .lastMessageAt(Instant.now())
                            .build();
                    return conversationRepository.save(newConv);
                });
        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(request.getContent())
                .build();
        message = messageRepository.save(message);

        conversation.setLastMessageAt(Instant.now());
        conversationRepository.save(conversation);

        MessageResponse messageResponse = MessageResponse.builder()
                .id(message.getId())
                .conversationId(conversation.getId())
                .senderId(sender.getId())
                .senderName(sender.getRecruiter() != null
                        ? sender.getRecruiter().getCompanyName()
                        : sender.getJobSeeker().getFullName())
                .senderAvatar(sender.getAvatarUrl())
                .content(message.getContent())
                .createdAt(message.getCreatedAt())
                .readAt(message.getReadAt())
                .isCurrentUser(true)
                .build();

        updateUnreadCount(receiver.getId());

        log.info("Message sent from {} to {}", sender.getId(), receiver.getId());

        return messageResponse;
    }

    private void updateUnreadCount(UUID userId) {
        try {
            Long unreadCount = getTotalUnreadCountForUser(userId);
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/unread-count",
                    UnreadCountEvent.builder().count(unreadCount).build()
            );
        } catch (Exception e) {
            log.error("Failed to update unread count for user {}", userId, e);
        }
    }

    private Long getTotalUnreadCountForUser(UUID userId) {
        List<Conversation> conversations = conversationRepository.findByUserId(userId);
        return conversations.stream()
                .mapToLong(conv -> messageRepository.countUnreadMessages(conv.getId(), userId))
                .sum();
    }

    @Override
    @Transactional
    public void markAsRead(UUID conversationId, UUID currentUserId) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));

        if(!conversation.containsUser(currentUserId)) {
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }

        List<Message> unreadMessages = messageRepository.findUnreadMessages(conversationId,  currentUserId);
        unreadMessages.forEach(Message::markAsRead);
        if (!unreadMessages.isEmpty()) {
            unreadMessages.forEach(Message::markAsRead);
            messageRepository.saveAll(unreadMessages);

            // Thông báo cho người gửi rằng message đã được đọc

            updateUnreadCount(currentUserId);

            log.info("Marked {} messages as read in conversation {}",
                    unreadMessages.size(), conversationId);
        }
        messageRepository.saveAll(unreadMessages);
    }

    @Override
    public Long getTotalUnreadCount() {
        UUID currentUserId = userService.getMyInfo().getId();

        List<Conversation> conversations = conversationRepository.findByUserId(currentUserId);
        return conversations.stream()
                .mapToLong(conv -> messageRepository.countUnreadMessages(conv.getId(), currentUserId)).sum();
    }
}
