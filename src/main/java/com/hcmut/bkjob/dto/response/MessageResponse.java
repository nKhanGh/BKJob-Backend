package com.hcmut.bkjob.dto.response;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    UUID id;
    UUID conversationId;
    UUID senderId;
    String senderName;
    String senderAvatar;
    String content;
    Instant createdAt;
    Instant readAt;
    Boolean isCurrentUser;
}