package com.hcmut.bkjob.controller;


import com.hcmut.bkjob.configuration.WebSocketEventListener;
import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.request.MessageSendRequest;
import com.hcmut.bkjob.dto.response.MessageResponse;
import com.hcmut.bkjob.dto.webSocket.ReadReceiptNotification;
import com.hcmut.bkjob.dto.webSocket.TypingNotification;
import com.hcmut.bkjob.dto.webSocket.UserStatusEvent;
import com.hcmut.bkjob.entity.Message;
import com.hcmut.bkjob.entity.User;
import com.hcmut.bkjob.enums.FolderName;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.MessageService;
import com.hcmut.bkjob.service.RedisService;
import com.hcmut.bkjob.service.S3Service;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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
    WebSocketEventListener eventListener;
    RedisService redis;
    S3Service s3Service;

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

    @PostMapping("/send-file")
    public ApiResponse<MessageResponse> sendFileMessage(@RequestParam MultipartFile file, @RequestParam String receiverEmail, Principal principal) throws IOException {
        String fileUrl = s3Service.uploadFile(file, FolderName.bkjobMessageFile);
        MessageSendRequest request = MessageSendRequest.builder()
                .receiverEmail(receiverEmail)
                .content(fileUrl)
                .build();
        sendMessage(request, principal);
        return ApiResponse.<MessageResponse>builder()
                .result(null)
                .message("File sent")
                .build();
    }


    @PutMapping("/conversations/{conversationId}/read")
    public ApiResponse<Void> markAsReadRest(@PathVariable UUID conversationId) {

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

    @MessageMapping("/user.online.request")
    public void sendOnlineUsers(Principal principal) {

        List<UserStatusEvent> result = new ArrayList<>();

        // Đang online
        Set<String> onlineKeys = redis.getKeys("ws:user:*");
        if (onlineKeys != null)
            for (String key : onlineKeys) {
                String userId = key.replace("ws:user:", "");
                String onlineStatus = redis.getValue(key);
                if("true".equals(onlineStatus)) {
                    result.add(
                            UserStatusEvent.builder()
                                    .userId(userId)
                                    .online(true)
                                    .timestamp(null)
                                    .build()
                    );
                }
            }

        Set<String> lastSeen = redis.getKeys("ws:lastSeen:*");
        if (lastSeen != null)
            for (String key : lastSeen) {
                String userId = key.replace("ws:lastSeen:", "");
                String timeStamp = redis.getValue(key);

                result.add(
                        UserStatusEvent.builder()
                                .userId(userId)
                                .online(false)
                                .timestamp(Instant.parse(timeStamp))
                                .build()
                );
            }

        messagingTemplate.convertAndSendToUser(principal.getName(), "/queue/user-status-init", result);
    }







}
