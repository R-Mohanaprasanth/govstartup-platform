package com.project.platform.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminDocumentResponse(
        UUID id,
        String type,
        UUID profileId,
        String documentType,
        String fileName,
        String contentType,
        Long fileSize,
        String verificationStatus,
        String verificationRemarks,
        String ownerName,
        String ownerEmail,
        Instant createdAt
) {}