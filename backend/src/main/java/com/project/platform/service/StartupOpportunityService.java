package com.project.platform.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupMatchingResult;
import com.project.platform.entity.User;
import com.project.platform.repository.StartupMatchingResultRepository;

@Service
@Transactional(readOnly = true)
public class StartupOpportunityService {

    private final UserService userService;
    private final StartupService startupService;
    private final StartupMatchingResultRepository resultRepository;

    public StartupOpportunityService(
            UserService userService,
            StartupService startupService,
            StartupMatchingResultRepository resultRepository) {
        this.userService = userService;
        this.startupService = startupService;
        this.resultRepository = resultRepository;
    }

    public List<OpportunityResponse> getMyOpportunities(String email) {
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User account not found."));

        Startup startup = startupService.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Create your startup profile first."));

        return resultRepository
                .findByStartupIdOrderByEvaluatedAtDesc(startup.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private OpportunityResponse toResponse(StartupMatchingResult result) {
        var problem = result.getProblem();

        return new OpportunityResponse(
                result.getId(),
                problem.getId(),
                problem.getTitle(),
                problem.getDescription(),
                problem.getDomain(),
                problem.getBudgetMin(),
                problem.getBudgetMax(),
                problem.getDeadline(),
                problem.getStatus(),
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

    public record OpportunityResponse(
            UUID matchingResultId,
            UUID problemId,
            String problemTitle,
            String problemDescription,
            String domain,
            BigDecimal budgetMin,
            BigDecimal budgetMax,
            LocalDate deadline,
            String problemStatus,
            String eligibilityStatus,
            JsonNode eligibilityReasons,
            JsonNode matchingExplanations,
            BigDecimal semanticScore,
            BigDecimal technologyScore,
            BigDecimal domainScore,
            BigDecimal experienceScore,
            BigDecimal budgetScore,
            BigDecimal otherScore,
            BigDecimal overallScore,
            Integer rankingPosition,
            Instant evaluatedAt
    ) {}
}