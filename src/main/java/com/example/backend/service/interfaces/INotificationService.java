package com.example.backend.service.interfaces;

import com.example.backend.entity.Notification;
import com.example.backend.entity.enums.NotificationType;

import java.util.List;

public interface INotificationService {
    Notification createNotification(Notification notification);
    Notification createNotification(Long userId, String title, String message, NotificationType type, String link);
    Notification getNotificationById(Long id);
    List<Notification> getUserNotifications(Long userId);
    List<Notification> getUnreadNotifications(Long userId);
    Notification markAsRead(Long notificationId);
    void markAllAsRead(Long userId);
    long getUnreadCount(Long userId);
    void deleteNotification(Long notificationId);
}
