package com.project.platform.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.DocumentAiAnalysis;

public interface DocumentAiAnalysisRepository
        extends JpaRepository<DocumentAiAnalysis, UUID> {

    List<DocumentAiAnalysis>
        findByGovernmentDocument_IdOrderByCreatedAtDesc(UUID documentId);

    List<DocumentAiAnalysis>
        findByStartupDocument_IdOrderByCreatedAtDesc(UUID documentId);
}