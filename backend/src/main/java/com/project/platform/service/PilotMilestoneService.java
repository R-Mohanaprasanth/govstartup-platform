package com.project.platform.service;

import java.time.Instant;
import java.time.LocalDate;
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
public class PilotMilestoneService {

    private static final Set<String> REVIEW_DECISIONS =
            Set.of("APPROVED", "REVISION_REQUIRED");

    private final PilotProjectRepository pilotRepository;
    private final PilotMilestoneRepository milestoneRepository;
    private final PilotMilestoneStatusHistoryRepository historyRepository;
    private final UserService userService;
    private final GovernmentDepartmentService departmentService;
    private final StartupService startupService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public PilotMilestoneService(
            PilotProjectRepository pilotRepository,
            PilotMilestoneRepository milestoneRepository,
            PilotMilestoneStatusHistoryRepository historyRepository,
            UserService userService,
            GovernmentDepartmentService departmentService,
            StartupService startupService,
            AuditLogService auditLogService,
            NotificationService notificationService) {
        this.pilotRepository = pilotRepository;
        this.milestoneRepository = milestoneRepository;
        this.historyRepository = historyRepository;
        this.userService = userService;
        this.departmentService = departmentService;
        this.startupService = startupService;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    public MilestoneResponse createMilestone(
            UUID pilotId, CreateMilestoneRequest request, String email) {

        User officer = getUser(email);
        GovernmentDepartment department = getDepartment(officer);

        if (request == null) {
            throw badRequest("Milestone details are required.");
        }

        PilotProject pilot = findGovernmentPilot(pilotId, department.getId());

        if (Set.of("COMPLETED", "CANCELLED").contains(pilot.getStatus())) {
            throw badRequest("Milestones cannot be added to a completed or cancelled pilot.");
        }

        validateCreateRequest(request, pilot);

        List<PilotMilestone> existing = milestoneRepository
                .findByPilotProjectIdAndPilotProjectProposalInvitationMatchingResultProblemDepartmentIdOrderByMilestoneOrderAscDueDateAsc(
                        pilotId, department.getId());

        if (existing.stream().anyMatch(
                item -> item.getMilestoneOrder().equals(request.milestoneOrder()))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A milestone with this order already exists for the pilot.");
        }

        Instant now = Instant.now();

        PilotMilestone milestone = new PilotMilestone();
        milestone.setPilotProject(pilot);
        milestone.setCreatedBy(officer);
        milestone.setTitle(request.title().trim());
        milestone.setDescription(request.description().trim());
        milestone.setDeliverables(clean(request.deliverables()));
        milestone.setPlannedStartDate(request.plannedStartDate());
        milestone.setDueDate(request.dueDate());
        milestone.setCompletionPercentage(0);
        milestone.setStatus("NOT_STARTED");
        milestone.setMilestoneOrder(request.milestoneOrder());
        milestone.setCreatedAt(now);
        milestone.setUpdatedAt(now);

        PilotMilestone saved = milestoneRepository.save(milestone);

        recordHistory(saved, officer, null, "NOT_STARTED",
                null, 0, "Milestone created.");

        auditLogService.log(
                officer,
                "MILESTONE_CREATED",
                "PILOT_MILESTONE",
                saved.getId(),
                "Created milestone '" + saved.getTitle()
                        + "' for pilot project " + pilotId);

        User startupUser = pilot.getProposal().getInvitation()
                .getMatchingResult().getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "New pilot milestone",
                "A new milestone was added to your pilot project: "
                        + saved.getTitle(),
                "MILESTONE",
                "PILOT_MILESTONE",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> getGovernmentMilestones(
            UUID pilotId, String email) {

        GovernmentDepartment department = getDepartment(getUser(email));
        findGovernmentPilot(pilotId, department.getId());

        return milestoneRepository
                .findByPilotProjectIdAndPilotProjectProposalInvitationMatchingResultProblemDepartmentIdOrderByMilestoneOrderAscDueDateAsc(
                        pilotId, department.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> getStartupMilestones(
            UUID pilotId, String email) {

        Startup startup = getStartup(getUser(email));
        findStartupPilot(pilotId, startup.getId());

        return milestoneRepository
                .findByPilotProjectIdAndPilotProjectProposalInvitationMatchingResultStartupIdOrderByMilestoneOrderAscDueDateAsc(
                        pilotId, startup.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MilestoneResponse updateProgress(
            UUID pilotId, UUID milestoneId,
            UpdateMilestoneProgressRequest request, String email) {

        User user = getUser(email);
        Startup startup = getStartup(user);

        if (request == null || request.completionPercentage() == null) {
            throw badRequest("Completion percentage is required.");
        }

        int percentage = request.completionPercentage();

        if (percentage < 0 || percentage > 100) {
            throw badRequest("Completion percentage must be between 0 and 100.");
        }

        PilotMilestone milestone =
                findStartupMilestone(milestoneId, pilotId, startup.getId());

        String previousStatus = milestone.getStatus();
        Integer previousPercentage = milestone.getCompletionPercentage();

        if (!Set.of("NOT_STARTED", "IN_PROGRESS", "REVISION_REQUIRED")
                .contains(previousStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This milestone cannot be updated in its current status.");
        }

        if (Boolean.TRUE.equals(request.submitForReview()) && percentage != 100) {
            throw badRequest(
                    "A milestone must reach 100% completion before submission for review.");
        }

        Instant now = Instant.now();

        milestone.setCompletionPercentage(percentage);
        milestone.setStatus(Boolean.TRUE.equals(request.submitForReview())
                ? "SUBMITTED"
                : percentage == 0 ? "NOT_STARTED" : "IN_PROGRESS");

        if (percentage > 0 && milestone.getActualStartDate() == null) {
            milestone.setActualStartDate(LocalDate.now());
        }

        milestone.setUpdatedAt(now);

        PilotMilestone saved = milestoneRepository.save(milestone);

        recordHistory(
                saved, user, previousStatus, saved.getStatus(),
                previousPercentage, percentage, clean(request.comments()));

        auditLogService.log(
                user,
                Boolean.TRUE.equals(request.submitForReview())
                        ? "MILESTONE_SUBMITTED_FOR_REVIEW"
                        : "MILESTONE_PROGRESS_UPDATED",
                "PILOT_MILESTONE",
                saved.getId(),
                "Milestone '" + saved.getTitle()
                        + "' progress updated from " + previousPercentage
                        + "% to " + percentage + "%. Status: "
                        + saved.getStatus());

        if (Boolean.TRUE.equals(request.submitForReview())) {
            User governmentUser = saved.getPilotProject().getProposal()
                    .getInvitation().getMatchingResult()
                    .getProblem().getDepartment().getUser();

            notificationService.createNotification(
                    governmentUser.getId(),
                    "Milestone submitted for review",
                    startup.getName() + " submitted milestone '"
                            + saved.getTitle() + "' for government review.",
                    "MILESTONE",
                    "PILOT_MILESTONE",
                    saved.getId());
        }

        return toResponse(saved);
    }

    public MilestoneResponse reviewMilestone(
            UUID pilotId, UUID milestoneId,
            ReviewMilestoneRequest request, String email) {

        User officer = getUser(email);
        GovernmentDepartment department = getDepartment(officer);

        if (request == null || request.decision() == null
                || request.decision().isBlank()) {
            throw badRequest("A review decision is required.");
        }

        String decision = request.decision().trim().toUpperCase();

        if (!REVIEW_DECISIONS.contains(decision)) {
            throw badRequest(
                    "Decision must be APPROVED or REVISION_REQUIRED.");
        }

        PilotMilestone milestone = findGovernmentMilestone(
                milestoneId, pilotId, department.getId());

        if (!"SUBMITTED".equals(milestone.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only submitted milestones can be reviewed.");
        }

        String previousStatus = milestone.getStatus();
        Integer previousPercentage = milestone.getCompletionPercentage();

        milestone.setStatus(decision);
        milestone.setUpdatedAt(Instant.now());

        if ("APPROVED".equals(decision)) {
            milestone.setCompletionPercentage(100);
            milestone.setCompletedAt(Instant.now());
        } else {
            milestone.setCompletedAt(null);
        }

        PilotMilestone saved = milestoneRepository.save(milestone);

        recordHistory(
                saved, officer, previousStatus, decision,
                previousPercentage, saved.getCompletionPercentage(),
                clean(request.comments()));

        auditLogService.log(
                officer,
                "MILESTONE_" + decision,
                "PILOT_MILESTONE",
                saved.getId(),
                "Government reviewed milestone '" + saved.getTitle()
                        + "' and set status to " + decision);

        User startupUser = saved.getPilotProject().getProposal()
                .getInvitation().getMatchingResult()
                .getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "Milestone review completed",
                "Your milestone '" + saved.getTitle()
                        + "' was " + decision.replace("_", " ").toLowerCase()
                        + (request.comments() == null || request.comments().isBlank()
                                ? "."
                                : ". Government comments: " + request.comments().trim()),
                "MILESTONE",
                "PILOT_MILESTONE",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MilestoneHistoryResponse> getGovernmentHistory(
            UUID pilotId, UUID milestoneId, String email) {

        GovernmentDepartment department = getDepartment(getUser(email));
        findGovernmentMilestone(milestoneId, pilotId, department.getId());

        return getHistory(milestoneId);
    }

    @Transactional(readOnly = true)
    public List<MilestoneHistoryResponse> getStartupHistory(
            UUID pilotId, UUID milestoneId, String email) {

        Startup startup = getStartup(getUser(email));
        findStartupMilestone(milestoneId, pilotId, startup.getId());

        return getHistory(milestoneId);
    }

    private List<MilestoneHistoryResponse> getHistory(UUID milestoneId) {
        return historyRepository
                .findByMilestoneIdOrderByCreatedAtDesc(milestoneId)
                .stream()
                .map(item -> new MilestoneHistoryResponse(
                        item.getId(),
                        item.getPreviousStatus(),
                        item.getNewStatus(),
                        item.getPreviousCompletionPercentage(),
                        item.getNewCompletionPercentage(),
                        item.getComments(),
                        item.getChangedBy().getFullName(),
                        item.getCreatedAt()))
                .toList();
    }

    private void validateCreateRequest(
            CreateMilestoneRequest request, PilotProject pilot) {

        if (request.title() == null || request.title().isBlank()
                || request.title().length() > 200) {
            throw badRequest("Enter a milestone title (maximum 200 characters).");
        }

        if (request.description() == null || request.description().isBlank()) {
            throw badRequest("Milestone description is required.");
        }

        if (request.description().length() > 10000) {
            throw badRequest("Milestone description is too long.");
        }

        if (request.deliverables() != null
                && request.deliverables().length() > 10000) {
            throw badRequest("Milestone deliverables are too long.");
        }

        if (request.plannedStartDate() == null || request.dueDate() == null) {
            throw badRequest("Planned start date and due date are required.");
        }

        if (request.dueDate().isBefore(request.plannedStartDate())) {
            throw badRequest("Due date cannot be before the planned start date.");
        }

        if (request.plannedStartDate().isBefore(pilot.getStartDate())
                || request.dueDate().isAfter(pilot.getExpectedEndDate())) {
            throw badRequest(
                    "Milestone dates must fall within the pilot project dates.");
        }

        if (request.milestoneOrder() == null || request.milestoneOrder() < 1) {
            throw badRequest("Milestone order must be a positive number.");
        }
    }

    private PilotProject findGovernmentPilot(UUID pilotId, UUID departmentId) {
        return pilotRepository
                .findByIdAndProposalInvitationMatchingResultProblemDepartmentId(
                        pilotId, departmentId)
                .orElseThrow(() -> notFound("Pilot project not found."));
    }

    private PilotProject findStartupPilot(UUID pilotId, UUID startupId) {
        return pilotRepository
                .findByIdAndProposalInvitationMatchingResultStartupId(
                        pilotId, startupId)
                .orElseThrow(() -> notFound("Pilot project not found."));
    }

    private PilotMilestone findGovernmentMilestone(
            UUID milestoneId, UUID pilotId, UUID departmentId) {

        return milestoneRepository
                .findByIdAndPilotProjectIdAndPilotProjectProposalInvitationMatchingResultProblemDepartmentId(
                        milestoneId, pilotId, departmentId)
                .orElseThrow(() -> notFound("Milestone not found."));
    }

    private PilotMilestone findStartupMilestone(
            UUID milestoneId, UUID pilotId, UUID startupId) {

        return milestoneRepository
                .findByIdAndPilotProjectIdAndPilotProjectProposalInvitationMatchingResultStartupId(
                        milestoneId, pilotId, startupId)
                .orElseThrow(() -> notFound("Milestone not found."));
    }

    private void recordHistory(
            PilotMilestone milestone, User user,
            String previousStatus, String newStatus,
            Integer previousPercentage, Integer newPercentage,
            String comments) {

        PilotMilestoneStatusHistory history =
                new PilotMilestoneStatusHistory();

        history.setMilestone(milestone);
        history.setChangedBy(user);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setPreviousCompletionPercentage(previousPercentage);
        history.setNewCompletionPercentage(newPercentage);
        history.setComments(comments);
        history.setCreatedAt(Instant.now());

        historyRepository.save(history);
    }

    private MilestoneResponse toResponse(PilotMilestone milestone) {
        LocalDate today = LocalDate.now();

        boolean overdue = milestone.getDueDate().isBefore(today)
                && !Set.of("APPROVED").contains(milestone.getStatus());

        return new MilestoneResponse(
                milestone.getId(),
                milestone.getPilotProject().getId(),
                milestone.getTitle(),
                milestone.getDescription(),
                milestone.getDeliverables(),
                milestone.getPlannedStartDate(),
                milestone.getDueDate(),
                milestone.getActualStartDate(),
                milestone.getCompletedAt(),
                milestone.getCompletionPercentage(),
                milestone.getStatus(),
                milestone.getMilestoneOrder(),
                overdue,
                milestone.getCreatedAt(),
                milestone.getUpdatedAt());
    }

    private User getUser(String email) {
        return userService.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User account not found."));
    }

    private GovernmentDepartment getDepartment(User user) {
        return departmentService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Government department profile not found."));
    }

    private Startup getStartup(User user) {
        return startupService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Startup profile not found."));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record CreateMilestoneRequest(
            String title,
            String description,
            String deliverables,
            LocalDate plannedStartDate,
            LocalDate dueDate,
            Integer milestoneOrder) {}

    public record UpdateMilestoneProgressRequest(
            Integer completionPercentage,
            String comments,
            Boolean submitForReview) {}

    public record ReviewMilestoneRequest(
            String decision,
            String comments) {}

    public record MilestoneResponse(
            UUID id,
            UUID pilotProjectId,
            String title,
            String description,
            String deliverables,
            LocalDate plannedStartDate,
            LocalDate dueDate,
            LocalDate actualStartDate,
            Instant completedAt,
            Integer completionPercentage,
            String status,
            Integer milestoneOrder,
            boolean overdue,
            Instant createdAt,
            Instant updatedAt) {}

    public record MilestoneHistoryResponse(
            UUID id,
            String previousStatus,
            String newStatus,
            Integer previousCompletionPercentage,
            Integer newCompletionPercentage,
            String comments,
            String changedBy,
            Instant createdAt) {}
}