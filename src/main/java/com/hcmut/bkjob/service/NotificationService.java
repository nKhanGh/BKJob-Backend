package com.hcmut.bkjob.service;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.NotificationRequest;
import com.hcmut.bkjob.dto.response.NotificationResponse;
import com.hcmut.bkjob.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NotificationService {
    public NotificationResponse createAndSendNotification(
            NotificationRequest request
    );

    public PageResponse<NotificationResponse> getNotifications(UUID userId, Pageable pageable);
    public Integer getUnreadCount(UUID userId);

    public void markAsRead(UUID notificationId, UUID userId);

    public void markAllAsRead(UUID userId);

    public void deleteNotification(UUID notificationId, UUID userId);
}
