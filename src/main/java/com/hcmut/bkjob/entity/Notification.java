package com.hcmut.bkjob.entity;

import com.hcmut.bkjob.enums.NotificationReference;
import com.hcmut.bkjob.enums.NotificationType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Notification extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(nullable = false)
    UUID userId;

    @Column(nullable = false)
    String title;

    @Column(nullable = false)
    String content;

    UUID referenceId;

    NotificationReference referenceType;

    @Column(nullable = false)
    NotificationType type;

    @Column(nullable = false)
    @Builder.Default
    Boolean isRead = false;

    Instant readAt;
}
