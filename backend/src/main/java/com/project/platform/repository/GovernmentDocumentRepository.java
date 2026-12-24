package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.GovernmentDocument;

public interface GovernmentDocumentRepository
        extends JpaRepository<GovernmentDocument, UUID> {

    List<GovernmentDocument> findByDepartmentId(UUID departmentId);

    Optional<GovernmentDocument> findByDepartmentIdAndDocumentType(
            UUID departmentId,
            String documentType);

    List<GovernmentDocument> findByVerificationStatus(String verificationStatus);
}
