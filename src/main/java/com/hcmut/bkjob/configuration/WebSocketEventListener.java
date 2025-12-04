package com.hcmut.bkjob.configuration;

import com.hcmut.bkjob.dto.webSocket.UserStatusEvent;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class WebSocketEventListener {
    SimpMessagingTemplate messagingTemplate;
    UserRepository userRepository;

    Map<String, String> onlineUsers = new ConcurrentHashMap<>();

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        if (headerAccessor.getUser() != null){
            String email = headerAccessor.getUser().getName();
            log.info("EMAIL:", email);
            UUID userId = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)).getId();
            /// ////////////////////
            onlineUsers.put(sessionId, userId.toString());
            log.info("online user {} connected with session {}", userId, sessionId);
                String principalName = headerAccessor.getUser().getName();

                log.info("🔌 User connected:");
                log.info("🔌   Principal: {}", principalName);
                log.info("🔌   Session: {}", sessionId);

            messagingTemplate.convertAndSend("/topic/user.online", UserStatusEvent
                    .builder()
                    .online(true)
                    .userId(userId.toString())
                    .build());

        }
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String userId = onlineUsers.remove(sessionId);

        if (userId != null) {
            log.info("User disconnected: {} with session: {}", userId, sessionId);
            messagingTemplate.convertAndSend("/topic/user.online", UserStatusEvent
                    .builder()
                    .online(false)
                    .userId(userId)
                    .build());
        }
    }

    public boolean isUserOnline(String userId) {
        return onlineUsers.containsValue(userId);
    }
}
