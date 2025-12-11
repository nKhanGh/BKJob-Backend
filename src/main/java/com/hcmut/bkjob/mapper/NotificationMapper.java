package com.hcmut.bkjob.mapper;

import com.hcmut.bkjob.dto.request.NotificationRequest;
import com.hcmut.bkjob.dto.response.NotificationResponse;
import com.hcmut.bkjob.entity.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationMapper {
    public Notification toEntity(NotificationRequest request) {
        return Notification.builder()
                .userId(request.getUserId())
                .title(request.getTitle())
                .content(request.getContent())
                .referenceId(request.getReferenceId())
                .referenceType(request.getReferenceType())
                .type(request.getType())
                .isRead(false)
                .build();
    }

    public NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId().toString())
                .title(notification.getTitle())
                .content(notification.getContent())
                .referenceId(notification.getReferenceId())
                .referenceType(notification.getReferenceType())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .type(notification.getType())
                .build();
    }
}
