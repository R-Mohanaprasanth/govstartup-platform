package com.project.platform.service;

import java.math.BigDecimal;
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
public class PilotProjectService {

    private static final Set<String> STATUSES = Set.of(
            "NOT_STARTED", "PLANNING", "IN_PROGRESS",
            "ON_HOLD", "COMPLETED", "CANCELLED");

    private final PilotProjectRepository pilotRepository;
    private final PilotProjectStatusHistoryRepository historyRepository;
    private final ProposalRepository proposalRepository;
    private final UserService userService;
    private final GovernmentDepartmentService departmentService;
    private final StartupService startupService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public PilotProjectService(
            PilotProjectRepository pilotRepository,
            PilotProjectStatusHistoryRepository historyRepository,
            ProposalRepository proposalRepository,
            UserService userService,
            GovernmentDepartmentService departmentService,
            StartupService startupService,
            AuditLogService auditLogService,
            NotificationService notificationService) {
        this.pilotRepository = pilotRepository;
        this.historyRepository = historyRepository;
        this.proposalRepository = proposalRepository;
        this.userService = userService;
        this.departmentService = departmentService;
        this.startupService = startupService;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    public PilotProjectResponse createPilot(
            UUID proposalId, CreatePilotRequest request, String email) {

        User officer = getUser(email);
        GovernmentDepartment department = getDepartment(officer);

        if (request == null) {
            throw badRequest("Pilot project details are required.");
        }

        Proposal proposal = proposalRepository
                .findByIdAndInvitationMatchingResultProblemDepartmentId(
                        proposalId, department.getId())
                .orElseThrow(() -> notFound("Accepted proposal not found."));

        if (!"ACCEPTED".equals(proposal.getStatus())) {
            throw badRequest(
                    "A pilot project can only be created from an accepted proposal.");
        }

        if (pilotRepository.existsByProposalId(proposalId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A pilot project already exists for this proposal.");
        }

        validateCreateRequest(request);

        PilotProject pilot = new PilotProject();
        pilot.setProposal(proposal);
        pilot.setCreatedBy(officer);
        pilot.setProjectObjectives(request.projectObjectives().trim());
        pilot.setApprovedBudget(request.approvedBudget());
        pilot.setStartDate(request.startDate());
        pilot.setExpectedEndDate(request.expectedEndDate());
        pilot.setStatus("NOT_STARTED");

        Instant now = Instant.now();
        pilot.setCreatedAt(now);
        pilot.setUpdatedAt(now);

        PilotProject saved = pilotRepository.save(pilot);

        recordHistory(
                saved, officer, null, "NOT_STARTED",
                "Pilot project created from accepted proposal.");

        auditLogService.log(
                officer,
                "PILOT_CREATED",
                "PILOT_PROJECT",
                saved.getId(),
                "Created pilot project from proposal: " + proposal.getTitle());

        User startupUser = proposal.getInvitation()
                .getMatchingResult().getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "New pilot project created",
                "A pilot project has been created for your accepted proposal: "
                        + proposal.getTitle(),
                "PILOT",
                "PILOT_PROJECT",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PilotProjectResponse> getGovernmentPilots(String email) {
        GovernmentDepartment department = getDepartment(getUser(email));

        return pilotRepository
                .findByProposalInvitationMatchingResultProblemDepartmentIdOrderByCreatedAtDesc(
                        department.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PilotProjectResponse getGovernmentPilot(
            UUID pilotId, String email) {
        GovernmentDepartment department = getDepartment(getUser(email));
        return toResponse(findPilot(pilotId, department.getId()));
    }

    public PilotProjectResponse updateStatus(
            UUID pilotId, UpdatePilotStatusRequest request, String email) {

        User officer = getUser(email);
        GovernmentDepartment department = getDepartment(officer);

        if (request == null || request.status() == null
                || request.status().isBlank()) {
            throw badRequest("A new pilot status is required.");
        }

        String newStatus = request.status().trim().toUpperCase();

        if (!STATUSES.contains(newStatus)) {
            throw badRequest("Invalid pilot project status.");
        }

        PilotProject pilot = findPilot(pilotId, department.getId());
        String previousStatus = pilot.getStatus();

        if (!isAllowedTransition(previousStatus, newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This pilot project cannot move from "
                            + previousStatus + " to " + newStatus + ".");
        }

        pilot.setStatus(newStatus);
        pilot.setUpdatedAt(Instant.now());

        if ("COMPLETED".equals(newStatus)) {
            pilot.setActualEndDate(LocalDate.now());
        }

        PilotProject saved = pilotRepository.save(pilot);

        recordHistory(
                saved, officer, previousStatus, newStatus,
                clean(request.comments()));

        auditLogService.log(
                officer,
                "PILOT_STATUS_CHANGED",
                "PILOT_PROJECT",
                saved.getId(),
                "Pilot status changed from " + previousStatus
                        + " to " + newStatus);

        User startupUser = saved.getProposal().getInvitation()
                .getMatchingResult().getStartup().getUser();

        notificationService.createNotification(
                startupUser.getId(),
                "Pilot project status updated",
                "Your pilot project '" + saved.getProposal().getTitle()
                        + "' status changed to " + newStatus.replace("_", " ") + ".",
                "PILOT",
                "PILOT_PROJECT",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PilotStatusHistoryResponse> getGovernmentPilotHistory(
            UUID pilotId, String email) {

        GovernmentDepartment department = getDepartment(getUser(email));
        findPilot(pilotId, department.getId());

        return historyRepository
                .findByPilotProjectIdOrderByCreatedAtDesc(pilotId)
                .stream()
                .map(item -> new PilotStatusHistoryResponse(
                        item.getId(),
                        item.getPreviousStatus(),
                        item.getNewStatus(),
                        item.getComments(),
                        item.getChangedBy().getFullName(),
                        item.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PilotProjectResponse> getStartupPilots(String email) {
        Startup startup = getStartup(getUser(email));

        return pilotRepository
                .findByProposalInvitationMatchingResultStartupIdOrderByCreatedAtDesc(
                        startup.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PilotProjectResponse getStartupPilot(UUID pilotId, String email) {
        Startup startup = getStartup(getUser(email));
        return toResponse(findStartupPilot(pilotId, startup.getId()));
    }

    @Transactional(readOnly = true)
    public List<PilotStatusHistoryResponse> getStartupPilotHistory(
            UUID pilotId, String email) {

        Startup startup = getStartup(getUser(email));
        findStartupPilot(pilotId, startup.getId());

        return historyRepository
                .findByPilotProjectIdOrderByCreatedAtDesc(pilotId)
                .stream()
                .map(item -> new PilotStatusHistoryResponse(
                        item.getId(),
                        item.getPreviousStatus(),
                        item.getNewStatus(),
                        item.getComments(),
                        item.getChangedBy().getFullName(),
                        item.getCreatedAt()))
                .toList();
    }

    private PilotProject findStartupPilot(UUID pilotId, UUID startupId) {
        return pilotRepository
                .findByIdAndProposalInvitationMatchingResultStartupId(
                        pilotId, startupId)
                .orElseThrow(() -> notFound("Pilot project not found."));
    }

    private Startup getStartup(User user) {
        return startupService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Startup profile not found."));
    }
    private void validateCreateRequest(CreatePilotRequest request) {
        if (request.projectObjectives() == null
                || request.projectObjectives().isBlank()
                || request.projectObjectives().length() > 10000) {
            throw badRequest(
                    "Enter pilot objectives (maximum 10000 characters).");
        }

        if (request.approvedBudget() == null
                || request.approvedBudget().compareTo(BigDecimal.ZERO) < 0) {
            throw badRequest("Approved budget must be zero or greater.");
        }

        if (request.startDate() == null || request.expectedEndDate() == null) {
            throw badRequest("Pilot start date and expected end date are required.");
        }

        if (request.expectedEndDate().isBefore(request.startDate())) {
            throw badRequest(
                    "Expected end date cannot be before the start date.");
        }
    }

    private boolean isAllowedTransition(String previous, String next) {
        if (previous == null || previous.equals(next)) {
            return false;
        }

        return switch (previous) {
            case "NOT_STARTED" ->
                    Set.of("PLANNING", "IN_PROGRESS", "CANCELLED").contains(next);
            case "PLANNING" ->
                    Set.of("IN_PROGRESS", "ON_HOLD", "CANCELLED").contains(next);
            case "IN_PROGRESS" ->
                    Set.of("ON_HOLD", "COMPLETED", "CANCELLED").contains(next);
            case "ON_HOLD" ->
                    Set.of("IN_PROGRESS", "CANCELLED").contains(next);
            default -> false;
        };
    }

    private PilotProject findPilot(UUID pilotId, UUID departmentId) {
        return pilotRepository
                .findByIdAndProposalInvitationMatchingResultProblemDepartmentId(
                        pilotId, departmentId)
                .orElseThrow(() -> notFound("Pilot project not found."));
    }

    private void recordHistory(
            PilotProject pilot, User officer,
            String previousStatus, String newStatus, String comments) {

        PilotProjectStatusHistory history =
                new PilotProjectStatusHistory();

        history.setPilotProject(pilot);
        history.setChangedBy(officer);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setComments(comments);
        history.setCreatedAt(Instant.now());

        historyRepository.save(history);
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

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private PilotProjectResponse toResponse(PilotProject pilot) {
        Proposal proposal = pilot.getProposal();
        StartupMatchingResult matching =
                proposal.getInvitation().getMatchingResult();
        GovernmentProblem problem = matching.getProblem();
        Startup startup = matching.getStartup();

        return new PilotProjectResponse(
                pilot.getId(),
                proposal.getId(),
                proposal.getTitle(),
                problem.getId(),
                problem.getTitle(),
                startup.getId(),
                startup.getName(),
                pilot.getProjectObjectives(),
                pilot.getApprovedBudget(),
                pilot.getStartDate(),
                pilot.getExpectedEndDate(),
                pilot.getActualEndDate(),
                pilot.getStatus(),
                pilot.getCreatedAt(),
                pilot.getUpdatedAt());
    }

    public record CreatePilotRequest(
            String projectObjectives,
            BigDecimal approvedBudget,
            LocalDate startDate,
            LocalDate expectedEndDate) {}

    public record UpdatePilotStatusRequest(
            String status,
            String comments) {}

    public record PilotProjectResponse(
            UUID id,
            UUID proposalId,
            String proposalTitle,
            UUID problemId,
            String problemTitle,
            UUID startupId,
            String startupName,
            String projectObjectives,
            BigDecimal approvedBudget,
            LocalDate startDate,
            LocalDate expectedEndDate,
            LocalDate actualEndDate,
            String status,
            Instant createdAt,
            Instant updatedAt) {}

    public record PilotStatusHistoryResponse(
            UUID id,
            String previousStatus,
            String newStatus,
            String comments,
            String changedBy,
            Instant createdAt) {}
}