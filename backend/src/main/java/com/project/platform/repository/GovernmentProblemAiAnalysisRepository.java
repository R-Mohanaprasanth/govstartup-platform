package com.project.platform.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.GovernmentProblemAiAnalysis;

public interface GovernmentProblemAiAnalysisRepository
        extends JpaRepository<GovernmentProblemAiAnalysis, UUID> {

    Optional<GovernmentProblemAiAnalysis> findByProblem_Id(UUID problemId);
}