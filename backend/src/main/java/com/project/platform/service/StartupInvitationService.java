package com.project.platform.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.project.platform.entity.*;
import com.project.platform.repository.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.databind.JsonNode;

@Service
@Transactional
public class StartupInvitationService {

    private final StartupInvitationRepository invitationRepository;
    private final StartupMatchingResultRepository matchingRepository;
    private final UserService userService;
    private final GovernmentDepartmentService departmentService;
    private final GovernmentProblemService problemService;
    private final StartupService startupService;
    private final NotificationService notificationService;

    public StartupInvitationService(
            StartupInvitationRepository invitationRepository,
            StartupMatchingResultRepository matchingRepository,
            UserService userService,
            GovernmentDepartmentService departmentService,
            GovernmentProblemService problemService,
            StartupService startupService,
            NotificationService notificationService) {
        this.invitationRepository = invitationRepository;
        this.matchingRepository = matchingRepository;
        this.userService = userService;
        this.departmentService = departmentService;
        this.problemService = problemService;
        this.startupService = startupService;
        this.notificationService = notificationService;
    }

    public InvitationResponse invite(
            UUID problemId, UUID matchingResultId,
            String email, String message) {

        GovernmentProblem problem = verifyProblemOwnership(problemId, email);

        StartupMatchingResult result = matchingRepository.findById(matchingResultId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Matching result not found."));

        if (!result.getProblem().getId().equals(problem.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Matching result does not belong to this problem.");
        }

        if (!"ELIGIBLE".equals(result.getEligibilityStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only eligible startups can be invited.");
        }

        if (invitationRepository.existsByMatchingResultId(matchingResultId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "An invitation already exists for this matching result.");
        }

        Instant now = Instant.now();
        StartupInvitation invitation = new StartupInvitation();
        invitation.setMatchingResult(result);
        invitation.setMessage(message);
        invitation.setStatus("PENDING");
        invitation.setInvitedAt(now);
        invitation.setCreatedAt(now);
        invitation.setUpdatedAt(now);

        StartupInvitation saved = invitationRepository.save(invitation);

        notificationService.createNotification(
                result.getStartup().getUser().getId(),
                "New government invitation",
                "Your startup has been invited to participate in the government problem: "
                        + problem.getTitle(),
                "INVITATION",
                "INVITATION",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InvitationResponse> getGovernmentInvitations(
            UUID problemId, String email) {

        verifyProblemOwnership(problemId, email);

        return invitationRepository
                .findByMatchingResultProblemIdOrderByInvitedAtDesc(problemId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<InvitationResponse> getStartupInvitations(String email) {
        Startup startup = getStartup(email);

        return invitationRepository
                .findByMatchingResultStartupIdOrderByInvitedAtDesc(startup.getId())
                .stream().map(this::toResponse).toList();
    }

    public InvitationResponse respond(
            UUID invitationId, String email, String requestedStatus) {

        Startup startup = getStartup(email);

        if (!"ACCEPTED".equals(requestedStatus)
                && !"DECLINED".equals(requestedStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Response must be ACCEPTED or DECLINED.");
        }

        StartupInvitation invitation = invitationRepository
                .findByIdAndMatchingResultStartupId(invitationId, startup.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invitation not found."));

        if (!"PENDING".equals(invitation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This invitation has already been answered.");
        }

        Instant now = Instant.now();
        invitation.setStatus(requestedStatus);
        invitation.setRespondedAt(now);
        invitation.setUpdatedAt(now);

        StartupInvitation saved = invitationRepository.save(invitation);

        User governmentUser = saved.getMatchingResult()
                .getProblem().getDepartment().getUser();

        notificationService.createNotification(
                governmentUser.getId(),
                "Startup invitation response",
                startup.getName() + " "
                        + requestedStatus.toLowerCase()
                        + " your invitation for the government problem: "
                        + saved.getMatchingResult().getProblem().getTitle(),
                "INVITATION",
                "INVITATION",
                saved.getId());

        return toResponse(saved);
    }

    private GovernmentProblem verifyProblemOwnership(UUID problemId, String email) {
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User account not found."));

        GovernmentDepartment department = departmentService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Government department profile not found."));

        return problemService.findByIdAndDepartmentId(problemId, department.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Government problem not found."));
    }

    private Startup getStartup(String email) {
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User account not found."));

        return startupService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Startup profile not found."));
    }

    private InvitationResponse toResponse(StartupInvitation invitation) {
        StartupMatchingResult result = invitation.getMatchingResult();
        GovernmentProblem problem = result.getProblem();
        Startup startup = result.getStartup();

        return new InvitationResponse(
                invitation.getId(),
                problem.getId(),
                problem.getTitle(),
                startup.getId(),
                startup.getName(),
                invitation.getMessage(),
                invitation.getStatus(),
                invitation.getInvitedAt(),
                invitation.getRespondedAt(),
                result.getEligibilityStatus(),
                result.getRankingPosition(),
                result.getOverallScore(),
                result.getSemanticScore(),
                result.getTechnologyScore(),
                result.getDomainScore(),
                result.getExperienceScore(),
                result.getBudgetScore(),
                result.getOtherScore(),
                result.getEligibilityReasons(),
                result.getMatchingExplanations()
        );
    }

    public record InvitationResponse(
            UUID invitationId,
            UUID problemId,
            String problemTitle,
            UUID startupId,
            String startupName,
            String message,
            String status,
            Instant invitedAt,
            Instant respondedAt,
            String eligibilityStatus,
            Integer rankingPosition,
            BigDecimal overallScore,
            BigDecimal semanticScore,
            BigDecimal technologyScore,
            BigDecimal domainScore,
            BigDecimal experienceScore,
            BigDecimal budgetScore,
            BigDecimal otherScore,
            JsonNode eligibilityReasons,
            JsonNode matchingExplanations
    ) {}
}