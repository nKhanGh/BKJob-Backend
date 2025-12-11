package com.hcmut.bkjob.dto.response;

import com.hcmut.bkjob.enums.NotificationReference;
import com.hcmut.bkjob.enums.NotificationType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationResponse {
    String id;
    String title;
    String content;
    UUID referenceId;
    NotificationType type;
    NotificationReference referenceType;
    Boolean isRead;
    Instant createdAt;
    Instant readAt;
}
