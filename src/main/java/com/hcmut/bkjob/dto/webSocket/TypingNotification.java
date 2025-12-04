package com.hcmut.bkjob.dto.webSocket;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TypingNotification {
     UUID userId;
     String receiverEmail;
     UUID conversationId;
     boolean isTyping;
}
