package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.StartupMatchingResult;

public interface StartupMatchingResultRepository
        extends JpaRepository<StartupMatchingResult, UUID> {

    @EntityGraph(attributePaths = {"problem", "startup"})
    List<StartupMatchingResult> findByProblemIdOrderByRankingPositionAsc(
            UUID problemId);

    @EntityGraph(attributePaths = {"problem", "startup"})
    List<StartupMatchingResult> findByProblemIdAndEligibilityStatusOrderByRankingPositionAsc(
            UUID problemId, String eligibilityStatus);

    @EntityGraph(attributePaths = {"problem", "startup"})
    Optional<StartupMatchingResult> findByProblemIdAndStartupId(
            UUID problemId, UUID startupId);

    @EntityGraph(attributePaths = {"problem", "startup"})
    List<StartupMatchingResult> findByStartupIdOrderByEvaluatedAtDesc(
            UUID startupId);
}