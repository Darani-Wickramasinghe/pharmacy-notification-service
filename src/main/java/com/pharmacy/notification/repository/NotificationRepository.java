package com.pharmacy.notification.repository;

import com.pharmacy.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(
            UUID userId
    );

    Page<Notification> findByUserId(UUID userId, Pageable pageable);

    Page<Notification> findByUserIdAndIsReadFalse(
            UUID userId,
            Pageable pageable
    );

    long countByUserIdAndIsReadFalse(UUID userId);

    Optional<Notification> findByNotificationIdAndUserId(
            UUID notificationId,
            UUID userId
    );

    boolean existsByUserIdAndNotificationTypeAndMessageContaining(
            UUID userId,
            String notificationType,
            String messagePart
    );

    boolean existsByUserIdAndNotificationTypeAndMessageContainingAndCreatedAtAfter(
            UUID userId,
            String notificationType,
            String messagePart,
            LocalDateTime after
    );

    @Modifying
    @Query("""
            UPDATE Notification n
            SET n.isRead = true, n.readAt = :now
            WHERE n.userId = :userId
              AND (n.isRead = false OR n.isRead IS NULL)
            """)
    int markAllAsRead(
            @Param("userId") UUID userId,
            @Param("now") LocalDateTime now
    );
}