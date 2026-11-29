package com.pharmacy.notification.dto;

import com.pharmacy.notification.entity.Notification;

import java.util.List;

public record NotificationPageResponse(
        List<Notification> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}