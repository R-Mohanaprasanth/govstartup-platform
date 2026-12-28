package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.Proposal;

public interface ProposalRepository extends JpaRepository<Proposal, UUID> {

    long countByStatus(String status);

    @Override
    @EntityGraph(attributePaths = {
        "invitation",
        "invitation.matchingResult",
        "invitation.matchingResult.problem",
        "invitation.matchingResult.problem.department",
        "invitation.matchingResult.startup"
    })
    List<Proposal> findAll();

    @EntityGraph(attributePaths = {
        "invitation",
        "invitation.matchingResult",
        "invitation.matchingResult.problem",
        "invitation.matchingResult.startup"
    })
    List<Proposal> findByInvitationMatchingResultStartupIdOrderBySubmittedAtDesc(UUID startupId);

    @EntityGraph(attributePaths = {
        "invitation",
        "invitation.matchingResult",
        "invitation.matchingResult.problem",
        "invitation.matchingResult.startup"
    })
    List<Proposal> findByInvitationMatchingResultProblemIdOrderBySubmittedAtDesc(UUID problemId);

    @EntityGraph(attributePaths = {
        "invitation",
        "invitation.matchingResult",
        "invitation.matchingResult.problem",
        "invitation.matchingResult.startup"
    })
    Optional<Proposal> findByIdAndInvitationMatchingResultProblemDepartmentId(
        UUID proposalId, UUID departmentId
    );

    @EntityGraph(attributePaths = {
        "invitation",
        "invitation.matchingResult",
        "invitation.matchingResult.problem",
        "invitation.matchingResult.startup"
    })
    Optional<Proposal> findByIdAndInvitationMatchingResultStartupId(
        UUID proposalId, UUID startupId
    );
    Optional<Proposal> findByInvitationId(UUID invitationId);


    @EntityGraph(attributePaths = {
        "invitation",
        "invitation.matchingResult",
        "invitation.matchingResult.problem",
        "invitation.matchingResult.problem.department",
        "invitation.matchingResult.startup"
    })
    List<Proposal> findByInvitationMatchingResultProblemDepartmentIdOrderBySubmittedAtDesc(
        UUID departmentId
    );
    boolean existsByInvitationId(UUID invitationId);
}