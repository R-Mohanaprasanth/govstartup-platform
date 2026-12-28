package com.project.platform.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminAuditLogResponse(
        UUID id,
        UUID actorUserId,
        String actorName,
        String actorEmail,
        String actionType,
        String entityType,
        UUID entityId,
        String description,
        Instant createdAt) {
}