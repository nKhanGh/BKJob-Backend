package com.hcmut.bkjob.configuration;

import com.hcmut.bkjob.dto.webSocket.UserStatusEvent;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.RedisService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class WebSocketEventListener {
    SimpMessagingTemplate messagingTemplate;
    UserRepository userRepository;
    RedisService redis;

    static final String SESSION_KEY = "ws:session:";  // sessionId -> userId
    static final String USER_ONLINE_KEY = "ws:user:"; // userId -> true/false
    static final String LAST_SEEN_KEY = "ws:lastSeen:"; // userId -> timestamp

    Map<String, String> onlineUsers = new ConcurrentHashMap<>();

    @Getter
    Map<String, Instant> lastSeen = new ConcurrentHashMap<>();

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        if (headerAccessor.getUser() != null){
            String email = headerAccessor.getUser().getName();
            UUID userId = userRepository.findByEmail(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND)).getId();
            // 1. map session → user
            redis.setValue(SESSION_KEY + sessionId, userId.toString(), 60, TimeUnit.SECONDS);

            // 2. user online
            redis.setValueNoExpire(USER_ONLINE_KEY + userId, "true");

            // 3. remove lastSeen
            redis.deleteKey(LAST_SEEN_KEY + userId);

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

        String userId = redis.getValue(SESSION_KEY + sessionId);
        redis.deleteKey(SESSION_KEY + sessionId);

        if (userId != null) {
            log.info("User disconnected: {} with session: {}", userId, sessionId);
            boolean stillOnline = hasOtherSessions(userId);
            if (!stillOnline) {

                redis.setValueNoExpire(USER_ONLINE_KEY + userId, "false");
                redis.setValueNoExpire(LAST_SEEN_KEY + userId, Instant.now().toString());

                messagingTemplate.convertAndSend("/topic/user.online", UserStatusEvent
                        .builder()
                        .online(false)
                        .userId(userId)
                        .timestamp(Instant.now())
                        .build());
            }

        }
    }


    private boolean hasOtherSessions(String userId) {
        Set<String> keys = redis.getKeys("ws:session:*");
        if (keys == null || keys.isEmpty())
            return false;
        for (String key : keys) {
            String uid = redis.getValue(key);
            if(userId.equals(uid)) {
                return true;
            }
        }
        return false; // simplified for now
    }

    public Collection<String> getOnlineUsers() {
        return onlineUsers.values();
    }

}
