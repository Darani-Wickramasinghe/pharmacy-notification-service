package com.pharmacy.notification.service;

import com.pharmacy.notification.dto.NotificationPageResponse;
import com.pharmacy.notification.entity.Notification;
import com.pharmacy.notification.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class NotificationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> getNotificationsForUser(UUID userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotificationsForUser(UUID userId) {
        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    public NotificationPageResponse getNotificationPage(
            UUID userId,
            boolean unreadOnly,
            int page,
            int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        PageRequest pageRequest = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Notification> result = unreadOnly
                ? notificationRepository
                .findByUserIdAndIsReadFalse(userId, pageRequest)
                : notificationRepository
                .findByUserId(userId, pageRequest);

        return new NotificationPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }

    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public Notification createNotification(
            UUID userId,
            String notificationType,
            String title,
            String message,
            String priority) {

        Notification notification = new Notification();

        notification.setUserId(userId);
        notification.setNotificationType(notificationType);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setPriority(priority);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification markAsRead(UUID notificationId, UUID userId) {

        Notification notification = findOwned(notificationId, userId);

        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification = notificationRepository.save(notification);
        }

        return notification;
    }

    @Transactional
    public int markAllAsRead(UUID userId) {
        return notificationRepository.markAllAsRead(
                userId,
                LocalDateTime.now());
    }

    @Transactional
    public void deleteNotification(UUID notificationId, UUID userId) {
        notificationRepository.delete(findOwned(notificationId, userId));
    }

    public boolean hasExistingNotification(
            UUID userId,
            String notificationType,
            String text,
            int windowDays) {

        if (windowDays > 0) {
            return notificationRepository
                    .existsByUserIdAndNotificationTypeAndMessageContainingAndCreatedAtAfter(
                            userId,
                            notificationType,
                            text,
                            LocalDateTime.now().minusDays(windowDays));
        }

        return notificationRepository
                .existsByUserIdAndNotificationTypeAndMessageContaining(
                        userId,
                        notificationType,
                        text);
    }

    private Notification findOwned(UUID notificationId, UUID userId) {

        return notificationRepository
                .findByNotificationIdAndUserId(notificationId, userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Notification not found"));
    }
}