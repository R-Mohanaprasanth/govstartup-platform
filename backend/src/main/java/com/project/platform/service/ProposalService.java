package com.project.platform.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.project.platform.entity.*;
import com.project.platform.repository.*;

@Service
@Transactional
public class ProposalService {

    private final ProposalRepository proposalRepository;
    private final ProposalStatusHistoryRepository historyRepository;
    private final StartupInvitationRepository invitationRepository;
    private final UserService userService;
    private final StartupService startupService;
    private final GovernmentDepartmentService departmentService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public ProposalService(
            ProposalRepository proposalRepository,
            ProposalStatusHistoryRepository historyRepository,
            StartupInvitationRepository invitationRepository,
            UserService userService,
            StartupService startupService,
            GovernmentDepartmentService departmentService,
            AuditLogService auditLogService,
            NotificationService notificationService) {
        this.proposalRepository = proposalRepository;
        this.historyRepository = historyRepository;
        this.invitationRepository = invitationRepository;
        this.userService = userService;
        this.startupService = startupService;
        this.departmentService = departmentService;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    public ProposalResponse submitProposal(
            SubmitProposalRequest request, String email) {

        User user = getUser(email);
        Startup startup = getStartup(user);

        if (request.invitationId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invitation ID is required.");
        }

        StartupInvitation invitation = invitationRepository
                .findByIdAndMatchingResultStartupId(
                        request.invitationId(), startup.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invitation not found."));

        if (!"ACCEPTED".equals(invitation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A proposal can only be submitted against an accepted invitation.");
        }

        if (!"OPEN".equals(invitation.getMatchingResult()
                .getProblem().getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This government problem is no longer open.");
        }

        Proposal proposal = proposalRepository
                .findByInvitationId(invitation.getId())
                .orElse(null);

        boolean isNewProposal = proposal == null;
        String previousStatus = isNewProposal
                ? null : proposal.getStatus();

        if (isNewProposal) {
            proposal = new Proposal();
            proposal.setInvitation(invitation);
        } else if (!"REVISION_REQUESTED".equals(previousStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A proposal already exists for this invitation.");
        }

        validateSubmission(request);

        proposal.setTitle(request.title().trim());
        proposal.setExecutiveSummary(request.executiveSummary().trim());
        proposal.setProposedSolution(request.proposedSolution().trim());
        proposal.setTechnicalApproach(clean(request.technicalApproach()));
        proposal.setImplementationPlan(clean(request.implementationPlan()));
        proposal.setExpectedOutcomes(clean(request.expectedOutcomes()));
        proposal.setRequestedBudget(request.requestedBudget());
        proposal.setEstimatedTimelineWeeks(request.estimatedTimelineWeeks());
        proposal.setStatus("SUBMITTED");
        proposal.setReviewedAt(null);
        Instant now = Instant.now();
        proposal.setSubmittedAt(now);
        proposal.setUpdatedAt(now);

        Proposal saved = proposalRepository.save(proposal);

        recordHistory(
                saved,
                user,
                previousStatus,
                "SUBMITTED",
                isNewProposal
                        ? "Proposal submitted by startup."
                        : "Revised proposal resubmitted by startup.");

        auditLogService.log(
                user,
                isNewProposal ? "PROPOSAL_SUBMITTED" : "PROPOSAL_RESUBMITTED",
                "PROPOSAL",
                saved.getId(),
                (isNewProposal ? "Submitted" : "Resubmitted")
                        + " proposal: " + saved.getTitle());
        User governmentUser = invitation.getMatchingResult()
                .getProblem().getDepartment().getUser();

        notificationService.createNotification(
                governmentUser.getId(),
                isNewProposal ? "New proposal submitted" : "Proposal resubmitted",
                startup.getName() + " "
                        + (isNewProposal ? "submitted" : "resubmitted")
                        + " a proposal: " + saved.getTitle(),
                "PROPOSAL",
                "PROPOSAL",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProposalResponse> getStartupProposals(String email) {
        Startup startup = getStartup(getUser(email));

        return proposalRepository
                .findByInvitationMatchingResultStartupIdOrderBySubmittedAtDesc(
                        startup.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProposalResponse getStartupProposal(UUID proposalId, String email) {
        Startup startup = getStartup(getUser(email));

        Proposal proposal = proposalRepository
                .findByIdAndInvitationMatchingResultStartupId(
                        proposalId, startup.getId())
                .orElseThrow(() -> notFound());

        return toResponse(proposal);
    }

    public ProposalResponse reviewProposal(
            UUID proposalId, ReviewProposalRequest request, String email) {

        User reviewer = getUser(email);
        GovernmentDepartment department = departmentService
                .findByUserId(reviewer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Government department profile not found."));

        Proposal proposal = proposalRepository
                .findByIdAndInvitationMatchingResultProblemDepartmentId(
                        proposalId, department.getId())
                .orElseThrow(() -> notFound());

        String previousStatus = proposal.getStatus();
        String newStatus = request.status();

        Set<String> allowed = Set.of(
                "UNDER_REVIEW", "REVISION_REQUESTED", "ACCEPTED", "REJECTED");

        if (!allowed.contains(newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid review status.");
        }

        if (!Set.of("SUBMITTED", "UNDER_REVIEW").contains(previousStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This proposal cannot be reviewed in its current status.");
        }

        if ("REVISION_REQUESTED".equals(newStatus)
                && (request.comments() == null
                || request.comments().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please provide comments explaining the requested revisions.");
        }

        proposal.setStatus(newStatus);
        Instant now = Instant.now();
        proposal.setReviewedAt(now);
        proposal.setUpdatedAt(now);

        Proposal saved = proposalRepository.save(proposal);

        recordHistory(
                saved, reviewer, previousStatus, newStatus,
                clean(request.comments()));

        auditLogService.log(
                reviewer,
                "PROPOSAL_" + newStatus,
                "PROPOSAL",
                saved.getId(),
                "Proposal review decision: " + newStatus
                        + " for proposal: " + saved.getTitle());
        User startupUser = saved.getInvitation()
                .getMatchingResult().getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "Proposal status updated",
                "Your proposal '" + saved.getTitle()
                        + "' has been updated to " + newStatus.replace("_", " ")
                        + (request.comments() == null || request.comments().isBlank()
                                ? "."
                                : ". Government comments: " + request.comments().trim()),
                "PROPOSAL",
                "PROPOSAL",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProposalHistoryResponse> getStartupProposalHistory(
            UUID proposalId, String email) {

        getStartupProposal(proposalId, email);
        return getHistory(proposalId);
    }

    @Transactional(readOnly = true)
    public List<ProposalHistoryResponse> getGovernmentProposalHistory(
            UUID proposalId, String email) {

        getGovernmentProposal(proposalId, email);
        return getHistory(proposalId);
    }

    @Transactional(readOnly = true)
    public List<ProposalResponse> getGovernmentProposals(String email) {
        GovernmentDepartment department = getDepartment(getUser(email));

        return proposalRepository
                .findByInvitationMatchingResultProblemDepartmentIdOrderBySubmittedAtDesc(
                        department.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProposalResponse getGovernmentProposal(
            UUID proposalId, String email) {

        GovernmentDepartment department = getDepartment(getUser(email));

        Proposal proposal = proposalRepository
                .findByIdAndInvitationMatchingResultProblemDepartmentId(
                        proposalId, department.getId())
                .orElseThrow(() -> notFound());

        return toResponse(proposal);
    }

    private List<ProposalHistoryResponse> getHistory(UUID proposalId) {
        return historyRepository.findByProposalIdOrderByCreatedAtDesc(proposalId)
                .stream()
                .map(item -> new ProposalHistoryResponse(
                        item.getId(),
                        item.getPreviousStatus(),
                        item.getNewStatus(),
                        item.getComments(),
                        item.getChangedBy().getFullName(),
                        item.getCreatedAt()))
                .toList();
    }

    private void recordHistory(
            Proposal proposal, User user,
            String previousStatus, String newStatus, String comments) {

        ProposalStatusHistory history = new ProposalStatusHistory();
        history.setProposal(proposal);
        history.setChangedBy(user);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setComments(comments);
        historyRepository.save(history);
    }

    private void validateSubmission(SubmitProposalRequest request) {
        if (request.title() == null || request.title().isBlank()
                || request.title().length() > 200) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a valid proposal title (maximum 200 characters).");
        }

        if (request.executiveSummary() == null
                || request.executiveSummary().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Executive summary is required.");
        }

        if (request.proposedSolution() == null
                || request.proposedSolution().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Proposed solution is required.");
        }

        if (request.requestedBudget() != null
                && request.requestedBudget().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Requested budget cannot be negative.");
        }

        if (request.estimatedTimelineWeeks() != null
                && request.estimatedTimelineWeeks() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Estimated timeline must be greater than zero.");
        }
    }

    private User getUser(String email) {
        return userService.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User account not found."));
    }

    private Startup getStartup(User user) {
        return startupService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Startup profile not found."));
    }

    private GovernmentDepartment getDepartment(User user) {
        return departmentService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Government department profile not found."));
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Proposal not found.");
    }

    private ProposalResponse toResponse(Proposal proposal) {
        StartupInvitation invitation = proposal.getInvitation();
        StartupMatchingResult matching = invitation.getMatchingResult();
        GovernmentProblem problem = matching.getProblem();
        Startup startup = matching.getStartup();

        return new ProposalResponse(
                proposal.getId(),
                invitation.getId(),
                problem.getId(),
                problem.getTitle(),
                startup.getId(),
                startup.getName(),
                proposal.getTitle(),
                proposal.getExecutiveSummary(),
                proposal.getProposedSolution(),
                proposal.getTechnicalApproach(),
                proposal.getImplementationPlan(),
                proposal.getExpectedOutcomes(),
                proposal.getRequestedBudget(),
                proposal.getEstimatedTimelineWeeks(),
                proposal.getStatus(),
                proposal.getSubmittedAt(),
                proposal.getReviewedAt());
    }

    public record SubmitProposalRequest(
            UUID invitationId,
            String title,
            String executiveSummary,
            String proposedSolution,
            String technicalApproach,
            String implementationPlan,
            String expectedOutcomes,
            BigDecimal requestedBudget,
            Integer estimatedTimelineWeeks) {}

    public record ReviewProposalRequest(
            String status,
            String comments) {}

    public record ProposalResponse(
            UUID id,
            UUID invitationId,
            UUID problemId,
            String problemTitle,
            UUID startupId,
            String startupName,
            String title,
            String executiveSummary,
            String proposedSolution,
            String technicalApproach,
            String implementationPlan,
            String expectedOutcomes,
            BigDecimal requestedBudget,
            Integer estimatedTimelineWeeks,
            String status,
            Instant submittedAt,
            Instant reviewedAt) {}

    public record ProposalHistoryResponse(
            UUID id,
            String previousStatus,
            String newStatus,
            String comments,
            String changedBy,
            Instant createdAt) {}
}