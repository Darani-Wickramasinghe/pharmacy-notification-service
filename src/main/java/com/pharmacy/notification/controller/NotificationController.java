package com.pharmacy.notification.controller;

import com.pharmacy.notification.dto.CreateNotificationRequest;
import com.pharmacy.notification.dto.NotificationPageResponse;
import com.pharmacy.notification.entity.Notification;
import com.pharmacy.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @Value("${internal.service.secret}")
    private String internalServiceSecret;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public NotificationPageResponse getNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {

        UUID userId = (UUID) authentication.getPrincipal();

        return notificationService.getNotificationPage(
                userId, unreadOnly, page, size);
    }

    @GetMapping("/unread")
    public List<Notification> getUnreadNotifications(
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        return notificationService.getUnreadNotificationsForUser(userId);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        return Map.of("count", notificationService.getUnreadCount(userId));
    }

    @PatchMapping("/{id}/read")
    public Notification markAsRead(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        return notificationService.markAsRead(id, userId);
    }

    @PatchMapping("/read-all")
    public Map<String, Integer> markAllAsRead(
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        return Map.of("updated", notificationService.markAllAsRead(userId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        notificationService.deleteNotification(id, userId);
    }


    @PostMapping
    public Notification createNotification(
            @RequestBody CreateNotificationRequest request,
            @RequestHeader("X-Internal-Secret") String providedSecret) {

        requireInternalSecret(providedSecret);

        return notificationService.createNotification(
                request.getUserId(),
                request.getNotificationType(),
                request.getTitle(),
                request.getMessage(),
                request.getPriority()
        );
    }

    @PostMapping("/exists")
    public boolean hasExistingNotification(
            @RequestParam UUID userId,
            @RequestParam String notificationType,
            @RequestParam String batchNumber,
            @RequestParam(defaultValue = "0") int windowDays,
            @RequestHeader("X-Internal-Secret") String providedSecret) {

        requireInternalSecret(providedSecret);

        return notificationService.hasExistingNotification(
                userId,
                notificationType,
                batchNumber,
                windowDays
        );
    }

    private void requireInternalSecret(String providedSecret) {

        boolean validSecret = MessageDigest.isEqual(
                internalServiceSecret.getBytes(StandardCharsets.UTF_8),
                providedSecret.getBytes(StandardCharsets.UTF_8)
        );

        if (!validSecret) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid internal service credentials"
            );
        }
    }
}