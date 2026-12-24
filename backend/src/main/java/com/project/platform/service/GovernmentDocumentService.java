package com.project.platform.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.entity.GovernmentDocument;
import com.project.platform.repository.GovernmentDocumentRepository;

@Service
@Transactional(readOnly = true)
public class GovernmentDocumentService {

    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "AUTHORIZATION_LETTER",
            "DEPARTMENT_PROOF",
            "OFFICER_ID",
            "APPOINTMENT_PROOF"
    );

    private final GovernmentDocumentRepository documentRepository;
    private final DocumentStorageService storageService;

    public GovernmentDocumentService(
            GovernmentDocumentRepository documentRepository,
            DocumentStorageService storageService) {

        this.documentRepository = documentRepository;
        this.storageService = storageService;
    }

    public List<GovernmentDocument> findByDepartmentId(UUID departmentId) {
        return documentRepository.findByDepartmentId(departmentId);
    }

    @Transactional
    public GovernmentDocument upload(
            GovernmentDepartment department,
            String documentType,
            MultipartFile file) {

        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException("Document type is required.");
        }

        String normalizedType = documentType.trim().toUpperCase(Locale.ROOT);

        if (!ALLOWED_DOCUMENT_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("Invalid government document type.");
        }

        GovernmentDocument existing = documentRepository
                .findByDepartmentIdAndDocumentType(
                        department.getId(), normalizedType)
                .orElse(null);

        if (existing != null &&
                !"REJECTED".equals(existing.getVerificationStatus())) {
            throw new IllegalArgumentException(
                    "This document already exists. Only rejected documents can be replaced."
            );
        }

        DocumentStorageService.StoredDocument stored =
                storageService.store(file);

        String previousStorageKey = existing == null
                ? null
                : existing.getStorageKey();

        GovernmentDocument document = existing == null
                ? new GovernmentDocument()
                : existing;

        document.setDepartment(department);
        document.setDocumentType(normalizedType);
        document.setFileName(stored.originalFileName());
        document.setStorageKey(stored.storageKey());
        document.setContentType(stored.contentType());
        document.setFileSize(stored.fileSize());
        document.setVerificationStatus("PENDING");
        document.setVerificationRemarks(null);
        document.setVerifiedAt(null);
        document.setVerifiedBy(null);

        try {
            GovernmentDocument saved =
                    documentRepository.saveAndFlush(document);

            if (previousStorageKey != null) {
                storageService.delete(previousStorageKey);
            }

            return saved;

        } catch (RuntimeException exception) {
            storageService.delete(stored.storageKey());
            throw exception;
        }
    }
}