package com.project.platform.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.platform.dto.NotificationResponse;
import com.project.platform.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            Principal principal) {
        return ResponseEntity.ok(
                notificationService.getMyNotifications(principal.getName()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            Principal principal) {
        return ResponseEntity.ok(Map.of(
                "unreadCount",
                notificationService.getUnreadCount(principal.getName())));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable UUID notificationId,
            Principal principal) {
        return ResponseEntity.ok(
                notificationService.markAsRead(
                        notificationId, principal.getName()));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Integer>> markAllAsRead(
            Principal principal) {
        return ResponseEntity.ok(Map.of(
                "updatedCount",
                notificationService.markAllAsRead(principal.getName())));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable UUID notificationId,
            Principal principal) {
        notificationService.deleteNotification(
                notificationId, principal.getName());
        return ResponseEntity.noContent().build();
    }
}