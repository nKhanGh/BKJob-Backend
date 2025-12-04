package com.hcmut.bkjob.controller;


import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.MessageSendRequest;
import com.hcmut.bkjob.dto.response.MessageResponse;
import com.hcmut.bkjob.dto.webSocket.ReadReceiptNotification;
import com.hcmut.bkjob.dto.webSocket.TypingNotification;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.MessageService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@RequestMapping("/messages")
public class MessageController {
    MessageService messageService;
    SimpMessagingTemplate messagingTemplate;
    UserService userService;
    UserRepository userRepository;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload MessageSendRequest request, Principal principal) {

        User sender = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        try{
            MessageResponse messageResponse = messageService.sendMessage(request, sender);

            messagingTemplate.convertAndSendToUser(
                    request.getReceiverEmail(),
                    "/queue/messages",
                    messageResponse
            );

            log.info("🔥 Attempting to send to sender: {}", messageResponse.getSenderId().toString());
            messagingTemplate.convertAndSendToUser(
                    sender.getEmail(),
                    "/queue/messages",
                    messageResponse
            );

            log.info("✅ Message sent successfully: {}", messageResponse.getId());
        } catch (Exception e) {
            log.error("❌ Error sending message", e);
        }
    }

    @MessageMapping("/chat.typing")
    public void sendTypingMessage(@Payload TypingNotification notification, Principal principal) {
        log.info(notification.getReceiverEmail());
        UUID userId = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)).getId();
        notification.setUserId(userId);
        log.info(notification.toString());
        messagingTemplate.convertAndSendToUser(notification.getReceiverEmail(), "/queue/typing", notification);
    }

    @MessageMapping("/chat.read")
    public void readMessage(@Payload UUID conversationId,  Principal principal) {
        User sender = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        try{
            messageService.markAsRead(conversationId, sender.getId());
            messagingTemplate.convertAndSend(
                    "/topic/conversation." + conversationId.toString(),
                    ReadReceiptNotification
                            .builder()
                            .conversationId(conversationId)
                            .userId(sender.getId().toString())
                            .build()
            );
        } catch (Exception e) {
            log.error("Error marking messages as read", e);
        }
    }

    @PostMapping
    public ApiResponse<MessageResponse> sendMessageRest(@RequestBody MessageSendRequest request) {
        User sender = userRepository.findByEmail(userService.getMyInfo().getEmail()).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        MessageResponse response = messageService.sendMessage(request, sender);

        // Vẫn broadcast qua WebSocket nếu có
        messagingTemplate.convertAndSendToUser(
                request.getReceiverEmail(),
                "/queue/messages",
                response
        );

        return ApiResponse.<MessageResponse>builder()
                .result(response)
                .build();
    }

    @PutMapping("/conversations/{conversationId}/read")
    public ApiResponse<Void> markAsReadRest(@RequestBody UUID conversationId) {

        messageService.markAsRead(conversationId, userService.getMyInfo().getId());

        ReadReceiptNotification receipt = ReadReceiptNotification.builder()
                .conversationId(conversationId)
                .userId(userService.getMyInfo().getId().toString())
                .build();

        messagingTemplate.convertAndSend("/topic/conversation." + conversationId.toString(), receipt);

        return ApiResponse.<Void>builder()
                .message("Messages marked as read")
                .build();
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> unreadCountRest() {
        return ApiResponse.<Long>builder()
                .result(messageService.getTotalUnreadCount())
                .build();
    }

}
