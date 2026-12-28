package com.project.platform.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupDocument;
import com.project.platform.repository.StartupDocumentRepository;
import com.project.platform.repository.UserRoleRepository;

@Service
@Transactional(readOnly = true)
public class StartupDocumentService {

    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "REGISTRATION_CERTIFICATE",
            "COMPANY_PAN",
            "AUTHORIZED_REPRESENTATIVE",
            "DIRECTOR_DETAILS",
            "COMPANY_PROFILE",
            "DPIIT_CERTIFICATE",
            "MSME_CERTIFICATE",
            "GST_CERTIFICATE",
            "PRODUCT_DEMO",
            "OTHER"
    );

    private final StartupDocumentRepository documentRepository;
    private final DocumentStorageService storageService;
    private final UserRoleRepository userRoleRepository;
    private final NotificationService notificationService;

    public StartupDocumentService(
            StartupDocumentRepository documentRepository,
            DocumentStorageService storageService,
            UserRoleRepository userRoleRepository,
            NotificationService notificationService) {

        this.documentRepository = documentRepository;
        this.storageService = storageService;
        this.userRoleRepository = userRoleRepository;
        this.notificationService = notificationService;
    }

    public List<StartupDocument> findByStartupId(UUID startupId) {
        return documentRepository.findByStartupId(startupId);
    }

    @Transactional
    public StartupDocument upload(
            Startup startup,
            String documentType,
            MultipartFile file) {

        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException("Document type is required.");
        }

        String normalizedType = documentType.trim().toUpperCase();

        if (!ALLOWED_DOCUMENT_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("Invalid startup document type.");
        }

        StartupDocument existing = documentRepository
                .findByStartupIdAndDocumentType(startup.getId(), normalizedType)
                .orElse(null);

        if (existing != null &&
                !"REJECTED".equals(existing.getVerificationStatus())) {
            throw new IllegalArgumentException(
                    "This document already exists. Only rejected documents can be replaced."
            );
        }

        boolean isResubmission = existing != null;

        DocumentStorageService.StoredDocument stored =
                storageService.store(file);

        String previousStorageKey = existing == null
                ? null
                : existing.getStorageKey();

        StartupDocument document = existing == null
                ? new StartupDocument()
                : existing;

        document.setStartup(startup);
        document.setDocumentType(normalizedType);
        document.setFileName(stored.originalFileName());
        document.setFileUrl(null);
        document.setStorageKey(stored.storageKey());
        document.setContentType(stored.contentType());
        document.setFileSize(stored.fileSize());
        document.setVerificationStatus("PENDING");
        document.setVerificationRemarks(null);
        document.setVerifiedAt(null);
        document.setVerifiedBy(null);

        StartupDocument saved;

        try {
            saved = documentRepository.saveAndFlush(document);

            if (previousStorageKey != null) {
                storageService.delete(previousStorageKey);
            }

        } catch (RuntimeException exception) {
            storageService.delete(stored.storageKey());
            throw exception;
        }

        String readableType = normalizedType.replace("_", " ");

        String title = isResubmission
                ? "Startup document resubmitted"
                : "New startup document submitted";

        String message = startup.getName()
                + (isResubmission ? " resubmitted " : " submitted ")
                + readableType
                + " for verification.";

        userRoleRepository.findByRole_NameAndUser_EnabledTrue("ADMIN")
                .forEach(userRole -> notificationService.createNotification(
                        userRole.getUser().getId(),
                        title,
                        message,
                        "DOCUMENT",
                        "STARTUP_DOCUMENT",
                        saved.getId()
                ));

        return saved;
    }
}