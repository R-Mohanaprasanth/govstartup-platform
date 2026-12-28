package com.project.platform.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        String title,
        String message,
        String notificationType,
        String referenceType,
        UUID referenceId,
        boolean read,
        Instant createdAt,
        Instant readAt) {
}
