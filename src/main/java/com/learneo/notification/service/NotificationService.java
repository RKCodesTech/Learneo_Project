package com.learneo.notification.service;

import com.learneo.notification.dto.NotificationResponse;
import com.learneo.notification.entity.Notification;
import com.learneo.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    // Method used by other services to trigger notifications
    public void createNotification(Long userId, String type, String message, Long referenceId) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setMessage(message);
        n.setReferenceId(referenceId);
        n.setRead(false);
        repo.insert(n);
    }

    public List<NotificationResponse> getMyNotifications(Long userId) {
        List<Notification> list = repo.findByUserId(userId);
        List<NotificationResponse> out = new ArrayList<>();
        for (Notification n : list) {
            out.add(toResponse(n));
        }
        return out;
    }

    public int getUnreadCount(Long userId) {
        return repo.countUnread(userId);
    }

    public void markAsRead(Long userId, Long id) {
        repo.markAsRead(id, userId);
    }

    public void markAllAsRead(Long userId) {
        repo.markAllAsRead(userId);
    }

    public void deleteNotification(Long userId, Long id) {
        repo.deleteById(id, userId);
    }

    public void clearAll(Long userId) {
        repo.deleteAllByUserId(userId);
    }

    private NotificationResponse toResponse(Notification n) {
        NotificationResponse res = new NotificationResponse();
        res.setId(n.getId());
        res.setType(n.getType());
        res.setMessage(n.getMessage());
        res.setReferenceId(n.getReferenceId());
        res.setRead(n.isRead());
        res.setCreatedAt(n.getCreatedAt());
        return res;
    }
}