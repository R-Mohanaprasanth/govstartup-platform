package com.project.platform.dto;

import java.util.UUID;

public record StartupDocumentResponse(
        UUID id,
        String documentType,
        String fileName,
        String contentType,
        Long fileSize,
        String verificationStatus,
        String verificationRemarks
) {
}