package com.hcmut.bkjob.configuration;

import com.hcmut.bkjob.dto.webSocket.UserStatusEvent;
import com.hcmut.bkjob.service.RedisService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OnStartupResetStatus {
    RedisService redis;
    SimpMessagingTemplate messagingTemplate;

    @PostConstruct
    public void resetAllUser(){

        Set<String> sessionKeys = redis.getKeys("ws:session:*");
        if (sessionKeys != null) {
            for (String key : sessionKeys) {
                redis.deleteKey(key);
            }
        }

        Set<String> keys = redis.getKeys("ws:user:*");

        for (String key : keys) {
            String userId = key.replace("ws:user:", "");
            String isOffline = redis.getValue(key);
            if(Objects.equals(isOffline, "false"))
                continue;
            redis.setValueNoExpire(key, "false");
            redis.setValueNoExpire("ws:lastSeen:" + userId, Instant.now().toString());
            messagingTemplate.convertAndSend("/topic/user.online",
                    UserStatusEvent.builder()
                            .online(false)
                            .userId(userId)
                            .timestamp(Instant.now())
                            .build()
            );
        }
    }


}
