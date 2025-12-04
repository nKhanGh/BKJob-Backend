package com.hcmut.bkjob.dto;

import com.hcmut.bkjob.enums.MessageType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WebSocketMessageDTO {
    UUID id;
    UUID conversationId;
    UUID senderId;
    String senderName;
    String senderAvatar;
    String content;
    Instant createdAt;
    MessageType type;
}
