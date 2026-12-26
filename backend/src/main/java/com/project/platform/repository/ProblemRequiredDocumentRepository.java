package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.ProblemRequiredDocument;

public interface ProblemRequiredDocumentRepository
        extends JpaRepository<ProblemRequiredDocument, UUID> {

    List<ProblemRequiredDocument> findByProblemId(UUID problemId);

    List<ProblemRequiredDocument> findByProblemIdAndMandatory(
            UUID problemId, Boolean mandatory);
}