package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotProject;

public interface PilotProjectRepository extends JpaRepository<PilotProject, UUID> {

    long countByStatus(String status);

    @Override
    @EntityGraph(attributePaths = {
        "proposal",
        "proposal.invitation",
        "proposal.invitation.matchingResult",
        "proposal.invitation.matchingResult.problem",
        "proposal.invitation.matchingResult.problem.department",
        "proposal.invitation.matchingResult.startup"
    })
    List<PilotProject> findAll();

    @EntityGraph(attributePaths = {
        "proposal",
        "proposal.invitation",
        "proposal.invitation.matchingResult",
        "proposal.invitation.matchingResult.problem",
        "proposal.invitation.matchingResult.startup"
    })
    List<PilotProject> findByProposalInvitationMatchingResultProblemDepartmentIdOrderByCreatedAtDesc(
            UUID departmentId);

    @EntityGraph(attributePaths = {
        "proposal",
        "proposal.invitation",
        "proposal.invitation.matchingResult",
        "proposal.invitation.matchingResult.problem",
        "proposal.invitation.matchingResult.startup"
    })
    Optional<PilotProject> findByIdAndProposalInvitationMatchingResultProblemDepartmentId(
            UUID pilotId, UUID departmentId);

    @EntityGraph(attributePaths = {
        "proposal",
        "proposal.invitation",
        "proposal.invitation.matchingResult",
        "proposal.invitation.matchingResult.problem",
        "proposal.invitation.matchingResult.startup"
    })
    List<PilotProject> findByProposalInvitationMatchingResultStartupIdOrderByCreatedAtDesc(
            UUID startupId);

    @EntityGraph(attributePaths = {
        "proposal",
        "proposal.invitation",
        "proposal.invitation.matchingResult",
        "proposal.invitation.matchingResult.problem",
        "proposal.invitation.matchingResult.startup"
    })
    Optional<PilotProject> findByIdAndProposalInvitationMatchingResultStartupId(
            UUID pilotId, UUID startupId);
    boolean existsByProposalId(UUID proposalId);
}