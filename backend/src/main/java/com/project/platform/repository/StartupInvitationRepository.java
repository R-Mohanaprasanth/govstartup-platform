package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.StartupInvitation;

public interface StartupInvitationRepository extends JpaRepository<StartupInvitation, UUID> {

    @EntityGraph(attributePaths = {
        "matchingResult",
        "matchingResult.problem",
        "matchingResult.startup"
    })
    List<StartupInvitation> findByMatchingResultProblemIdOrderByInvitedAtDesc(UUID problemId);

    @EntityGraph(attributePaths = {
        "matchingResult",
        "matchingResult.problem",
        "matchingResult.startup"
    })
    List<StartupInvitation> findByMatchingResultStartupIdOrderByInvitedAtDesc(UUID startupId);

    @EntityGraph(attributePaths = {
        "matchingResult",
        "matchingResult.problem",
        "matchingResult.startup"
    })
    Optional<StartupInvitation> findByIdAndMatchingResultStartupId(UUID id, UUID startupId);

    boolean existsByMatchingResultId(UUID matchingResultId);
}