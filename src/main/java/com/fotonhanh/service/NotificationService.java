package com.fotonhanh.service;

import com.fotonhanh.model.notification.CreateNotificationDto;
import com.fotonhanh.model.notification.NotificationDto;

import java.util.List;

public interface NotificationService {
    NotificationDto createNotification(CreateNotificationDto dto);
    List<NotificationDto> getNotificationsByUser(Long userId);
    void markAsRead(Long id);
}
