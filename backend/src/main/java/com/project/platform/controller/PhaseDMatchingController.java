package com.project.platform.controller;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.project.platform.entity.GovernmentDepartment;
import com.project.platform.entity.StartupMatchingResult;
import com.project.platform.entity.User;
import com.project.platform.repository.StartupMatchingResultRepository;
import com.project.platform.repository.StartupTechnologyRepository;
import com.project.platform.service.GovernmentDepartmentService;
import com.project.platform.service.GovernmentProblemService;
import com.project.platform.service.PhaseDMatchingPersistenceService;
import com.project.platform.service.PhaseDMatchingPersistenceService.PersistenceSummary;
import com.project.platform.service.UserService;

@RestController
@RequestMapping("/api/government/problems/{problemId}/phase-d/matches")
@PreAuthorize("hasRole('GOVERNMENT')")
public class PhaseDMatchingController {

    private final UserService userService;
    private final GovernmentDepartmentService departmentService;
    private final GovernmentProblemService problemService;
    private final PhaseDMatchingPersistenceService persistenceService;
    private final StartupMatchingResultRepository resultRepository;
    private final StartupTechnologyRepository technologyRepository;

    public PhaseDMatchingController(
            UserService userService,
            GovernmentDepartmentService departmentService,
            GovernmentProblemService problemService,
            PhaseDMatchingPersistenceService persistenceService,
            StartupMatchingResultRepository resultRepository,
            StartupTechnologyRepository technologyRepository) {

        this.userService = userService;
        this.departmentService = departmentService;
        this.problemService = problemService;
        this.persistenceService = persistenceService;
        this.resultRepository = resultRepository;
        this.technologyRepository = technologyRepository;
    }

    private void verifyProblemOwnership(UUID problemId, UserDetails principal) {
        User user = userService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "User account not found."));

        GovernmentDepartment department = departmentService.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Government department profile not found."));

        problemService.findByIdAndDepartmentId(problemId, department.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Government problem not found."));
    }

    @PostMapping("/evaluate")
    public ResponseEntity<PersistenceSummary> evaluateAndSave(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable UUID problemId) {

        verifyProblemOwnership(problemId, principal);
        return ResponseEntity.ok(persistenceService.evaluateAndSave(problemId));
    }

    @GetMapping
    public ResponseEntity<List<PhaseDMatchResponse>> getResults(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable UUID problemId) {

        verifyProblemOwnership(problemId, principal);

        List<PhaseDMatchResponse> responses =
                resultRepository.findByProblemIdOrderByRankingPositionAsc(problemId)
                .stream()
                .sorted(java.util.Comparator
                        .comparing((StartupMatchingResult result) ->
                                !"ELIGIBLE".equals(result.getEligibilityStatus()))
                        .thenComparing(
                                StartupMatchingResult::getRankingPosition,
                                java.util.Comparator.nullsLast(
                                        java.util.Comparator.naturalOrder()))
                        .thenComparing(
                                result -> result.getStartup().getName(),
                                java.util.Comparator.nullsLast(
                                        String.CASE_INSENSITIVE_ORDER)))
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{startupId}")
    public ResponseEntity<PhaseDMatchResponse> getStartupResult(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable UUID problemId,
            @PathVariable UUID startupId) {

        verifyProblemOwnership(problemId, principal);

        StartupMatchingResult result =
                resultRepository.findByProblemIdAndStartupId(problemId, startupId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Matching result not found."));

        return ResponseEntity.ok(toResponse(result));
    }

    private PhaseDMatchResponse toResponse(StartupMatchingResult result) {
        var startup = result.getStartup();

        List<String> technologies = technologyRepository
                .findByStartupId(startup.getId())
                .stream()
                .map(technology -> technology.getTechnologyName())
                .toList();

        return new PhaseDMatchResponse(
                result.getId(),
                result.getProblem().getId(),
                startup.getId(),
                startup.getName(),
                startup.getSector(),
                technologies,
                result.getEligibilityStatus(),
                result.getEligibilityReasons(),
                result.getMatchingExplanations(),
                result.getSemanticScore(),
                result.getTechnologyScore(),
                result.getDomainScore(),
                result.getExperienceScore(),
                result.getBudgetScore(),
                result.getOtherScore(),
                result.getOverallScore(),
                result.getRankingPosition(),
                result.getEvaluatedAt()
        );
    }

    public record PhaseDMatchResponse(
            UUID resultId,
            UUID problemId,
            UUID startupId,
            String startupName,
            String sector,
            List<String> technologies,
            String eligibilityStatus,
            JsonNode eligibilityReasons,
            JsonNode matchingExplanations,
            java.math.BigDecimal semanticScore,
            java.math.BigDecimal technologyScore,
            java.math.BigDecimal domainScore,
            java.math.BigDecimal experienceScore,
            java.math.BigDecimal budgetScore,
            java.math.BigDecimal otherScore,
            java.math.BigDecimal overallScore,
            Integer rankingPosition,
            Instant evaluatedAt
    ) {}
}