package com.hcmut.bkjob.controller;

import com.hcmut.bkjob.dto.ApiResponse;
import com.hcmut.bkjob.dto.PageResponse;
import com.hcmut.bkjob.dto.response.NotificationResponse;
import com.hcmut.bkjob.repository.NotificationRepository;
import com.hcmut.bkjob.service.NotificationService;
import com.hcmut.bkjob.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Pageable;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationController {
    NotificationService notificationService;
    UserService userService;

    @GetMapping
    public ApiResponse<PageResponse<NotificationResponse>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UUID userId = userService.getMyInfo().getId();
        return ApiResponse.<PageResponse<NotificationResponse>>builder()
                .result(notificationService.getNotifications(userId, PageRequest.of(page, size)))
                .build();
    }

    @GetMapping("/unread-count")
    public ApiResponse<Integer> getMyUnreadCount() {
        UUID userId = userService.getMyInfo().getId();
        return ApiResponse.<Integer>builder()
                .result(notificationService.getUnreadCount(userId))
                .build();
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable UUID id) {
        UUID userId = userService.getMyInfo().getId();
        notificationService.markAsRead(id, userId);
        return ApiResponse.<Void>builder()
                .message("Notification mark as read")
                .build();
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAsReadAll() {
        UUID userId = userService.getMyInfo().getId();
        notificationService.markAllAsRead(userId);
        return ApiResponse.<Void>builder()
                .message("All notifications marked as read")
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteNotification(@PathVariable UUID id) {
        UUID userId = userService.getMyInfo().getId();
        notificationService.deleteNotification(id, userId);
        return ApiResponse.<Void>builder()
                .message("Notification deleted")
                .build();
    }
}
