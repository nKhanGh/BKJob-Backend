package com.hcmut.bkjob.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationResponse {
    UUID id;
    UUID otherUserId;
    String otherUserName;
    String otherUserAvatar;
    String otherUserEmail;
    String lastMessage;
    Instant lastMessageAt;
    Long unreadCount;
    boolean isYourLastMessage;
}
