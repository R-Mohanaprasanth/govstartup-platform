package com.project.platform.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.project.platform.entity.PilotMilestone;

public interface PilotMilestoneRepository
        extends JpaRepository<PilotMilestone, UUID> {

    @EntityGraph(attributePaths = {
        "pilotProject",
        "pilotProject.proposal",
        "pilotProject.proposal.invitation",
        "pilotProject.proposal.invitation.matchingResult",
        "pilotProject.proposal.invitation.matchingResult.problem",
        "pilotProject.proposal.invitation.matchingResult.startup",
        "createdBy"
    })
    List<PilotMilestone>
    findByPilotProjectIdAndPilotProjectProposalInvitationMatchingResultProblemDepartmentIdOrderByMilestoneOrderAscDueDateAsc(
            UUID pilotId, UUID departmentId);

    @EntityGraph(attributePaths = {
        "pilotProject",
        "pilotProject.proposal",
        "pilotProject.proposal.invitation",
        "pilotProject.proposal.invitation.matchingResult",
        "pilotProject.proposal.invitation.matchingResult.problem",
        "pilotProject.proposal.invitation.matchingResult.startup",
        "createdBy"
    })
    Optional<PilotMilestone>
    findByIdAndPilotProjectIdAndPilotProjectProposalInvitationMatchingResultProblemDepartmentId(
            UUID milestoneId, UUID pilotId, UUID departmentId);

    @EntityGraph(attributePaths = {
        "pilotProject",
        "pilotProject.proposal",
        "pilotProject.proposal.invitation",
        "pilotProject.proposal.invitation.matchingResult",
        "pilotProject.proposal.invitation.matchingResult.problem",
        "pilotProject.proposal.invitation.matchingResult.startup",
        "createdBy"
    })
    List<PilotMilestone>
    findByPilotProjectIdAndPilotProjectProposalInvitationMatchingResultStartupIdOrderByMilestoneOrderAscDueDateAsc(
            UUID pilotId, UUID startupId);

    @EntityGraph(attributePaths = {
        "pilotProject",
        "pilotProject.proposal",
        "pilotProject.proposal.invitation",
        "pilotProject.proposal.invitation.matchingResult",
        "pilotProject.proposal.invitation.matchingResult.problem",
        "pilotProject.proposal.invitation.matchingResult.startup",
        "createdBy"
    })
    Optional<PilotMilestone>
    findByIdAndPilotProjectIdAndPilotProjectProposalInvitationMatchingResultStartupId(
            UUID milestoneId, UUID pilotId, UUID startupId);

    long countByPilotProjectId(UUID pilotId);

    long countByStatus(String status);
}