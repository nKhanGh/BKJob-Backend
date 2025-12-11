package com.hcmut.bkjob.service.impl;

import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.request.NotificationEvent;
import com.hcmut.bkjob.dto.request.NotificationRequest;
import com.hcmut.bkjob.dto.response.NotificationResponse;
import com.hcmut.bkjob.entity.Notification;
import com.hcmut.bkjob.enums.NotificationType;
import com.hcmut.bkjob.exception.AppException;
import com.hcmut.bkjob.exception.ErrorCode;
import com.hcmut.bkjob.mapper.NotificationMapper;
import com.hcmut.bkjob.repository.NotificationRepository;
import com.hcmut.bkjob.repository.UserRepository;
import com.hcmut.bkjob.service.NotificationService;
import com.hcmut.bkjob.service.RedisService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.model.NotificationConfiguration;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    NotificationRepository notificationRepository;
    NotificationMapper notificationMapper;
    SimpMessagingTemplate messagingTemplate;
    RedisService redisService;
    UserRepository userRepository;

    private static final String USER_ONLINE_KEY = "ws:user:";

    @Override
    public NotificationResponse createAndSendNotification(NotificationRequest request) {
        Notification notification =notificationMapper.toEntity(request);
        notificationRepository.save(notification);
        Integer unreadCount = notificationRepository.countUnreadByUserId(request.getUserId());
        String isOnline = redisService.getValue(USER_ONLINE_KEY + request.getUserId());
        if ("true".equals(isOnline)) {
            NotificationEvent event = NotificationEvent.builder()
                    .id(notification.getId())
                    .userId(request.getUserId())
                    .title(request.getTitle())
                    .content(request.getContent())
                    .referenceId(request.getReferenceId())
                    .referenceType(request.getReferenceType())
                    .type(notification.getType())
                    .unreadCount(unreadCount)
                    .createdAt(Instant.now())
                    .build();
            String email = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND))
                            .getEmail();
            messagingTemplate.convertAndSendToUser(email, "/queue/notifications", event);
            log.info("Sent notification to user {} via WebSocket", request.getUserId());
        } else {
            log.info("User {} is offline, notification saved to DB only", request.getUserId());
        }

        return notificationMapper.toResponse(notification);
    }

    @Override
    public PageResponse<NotificationResponse> getNotifications(UUID userId, Pageable pageable) {
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.<NotificationResponse>builder()
                .items(page.getContent().stream().map(notificationMapper::toResponse).toList())
                .page(pageable.getPageNumber())
                .size(page.getSize())
                .totalPages(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .build();
    }

    @Override
    public Integer getUnreadCount(UUID userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public void markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));
        if (!notification.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }

        if(!notification.getIsRead()) {
            notification.setIsRead(true);
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
        }
    }

    @Override
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    @Override
    public void deleteNotification(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_FOUND));
        if (!notification.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZATION);
        }

        notificationRepository.deleteById(notificationId);
    }
}
