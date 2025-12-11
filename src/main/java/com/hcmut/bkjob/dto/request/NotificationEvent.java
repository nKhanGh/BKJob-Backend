package com.hcmut.bkjob.dto.request;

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
public class NotificationEvent {
    UUID id;
    UUID userId;
    String title;
    String content;
    UUID referenceId;
    NotificationReference referenceType;
    NotificationType type;
    Integer unreadCount;
    Instant createdAt;
}
