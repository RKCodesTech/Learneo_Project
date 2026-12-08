package com.learneo.notification.controller;

import com.learneo.common.dto.ApiResponse;
import com.learneo.notification.dto.NotificationResponse;
import com.learneo.notification.service.NotificationService;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications(Authentication authentication) {
        Long userId = currentUserId(authentication);
        List<NotificationResponse> res = notificationService.getMyNotifications(userId);
        return ResponseEntity.ok(ApiResponse.success("Notifications fetched", res));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Integer>> getUnreadCount(Authentication authentication) {
        Long userId = currentUserId(authentication);
        int count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.success("Unread count fetched", count));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(Authentication authentication, @PathVariable Long id) {
        Long userId = currentUserId(authentication);
        notificationService.markAsRead(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read"));
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(Authentication authentication) {
        Long userId = currentUserId(authentication);
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read"));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userService.findEntityByEmail(authentication.getName());
        return user.getId();
    }
}