package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.StartupDocument;

public interface StartupDocumentRepository
        extends JpaRepository<StartupDocument, UUID> {

    List<StartupDocument> findByStartupId(UUID startupId);

    List<StartupDocument> findByDocumentType(String documentType);

    List<StartupDocument> findByVerificationStatus(String verificationStatus);

    Optional<StartupDocument> findByStartupIdAndDocumentType(
            UUID startupId,
            String documentType
    );
}