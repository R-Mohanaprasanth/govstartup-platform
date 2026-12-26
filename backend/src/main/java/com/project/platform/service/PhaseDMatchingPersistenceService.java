package com.project.platform.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.entity.MatchingWeightConfiguration;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupMatchingResult;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.repository.MatchingWeightConfigurationRepository;
import com.project.platform.repository.StartupMatchingResultRepository;
import com.project.platform.repository.StartupRepository;
import com.project.platform.service.PhaseDMatchingScoringService.PhaseDMatchResult;
import com.project.platform.service.StartupEligibilityService.EligibilityResult;

@Service
@Transactional
public class PhaseDMatchingPersistenceService {

    private final GovernmentProblemRepository problemRepository;
    private final StartupRepository startupRepository;
    private final StartupMatchingResultRepository resultRepository;
    private final MatchingWeightConfigurationRepository weightRepository;
    private final StartupEligibilityService eligibilityService;
    private final PhaseDMatchingScoringService scoringService;
    private final ObjectMapper objectMapper;

    public PhaseDMatchingPersistenceService(
            GovernmentProblemRepository problemRepository,
            StartupRepository startupRepository,
            StartupMatchingResultRepository resultRepository,
            MatchingWeightConfigurationRepository weightRepository,
            StartupEligibilityService eligibilityService,
            PhaseDMatchingScoringService scoringService,
            ObjectMapper objectMapper) {

        this.problemRepository = problemRepository;
        this.startupRepository = startupRepository;
        this.resultRepository = resultRepository;
        this.weightRepository = weightRepository;
        this.eligibilityService = eligibilityService;
        this.scoringService = scoringService;
        this.objectMapper = objectMapper;
    }

    public PersistenceSummary evaluateAndSave(UUID problemId) {

        GovernmentProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Government problem not found."));

        MatchingWeightConfiguration weights = weightRepository.findByActiveTrue()
                .orElseThrow(() -> new IllegalStateException(
                        "No active Phase D matching weight configuration exists."));

        // Calculate scores for all eligible startups.
        List<PhaseDMatchResult> scoredMatches =
                scoringService.scoreAllStartups(problemId);

        Map<UUID, PhaseDMatchResult> scoresByStartup = new HashMap<>();

        for (PhaseDMatchResult match : scoredMatches) {
            scoresByStartup.put(match.startupId(), match);
        }

        // Evaluate every currently verified startup, including rejected ones.
        List<Startup> startups =
                startupRepository.findAll();

        List<EvaluatedStartup> evaluated = new ArrayList<>();

        for (Startup startup : startups) {

            EligibilityResult eligibility =
                    eligibilityService.evaluate(problemId, startup.getId());

            PhaseDMatchResult score =
                    scoresByStartup.get(startup.getId());

            if (eligibility.eligible() && score == null) {
                throw new IllegalStateException(
                        "Eligible startup has no matching score: "
                        + startup.getId());
            }

            evaluated.add(new EvaluatedStartup(
                    startup,
                    eligibility,
                    score
            ));
        }

        // Rank eligible startups by overall score, highest first.
        List<EvaluatedStartup> ranked = evaluated.stream()
                .filter(item -> item.eligibility().eligible())
                .sorted(
                        Comparator
                                .comparing(
                                        (EvaluatedStartup item) ->
                                                item.score().overallScore())
                                .reversed()
                                .thenComparing(
                                        item -> item.startup().getName(),
                                        Comparator.nullsLast(
                                                String.CASE_INSENSITIVE_ORDER))
                )
                .toList();

        Map<UUID, Integer> rankingByStartup = new HashMap<>();

        for (int i = 0; i < ranked.size(); i++) {
            rankingByStartup.put(
                    ranked.get(i).startup().getId(),
                    i + 1
            );
        }

        // Persist both eligible and ineligible evaluation results.
        List<StartupMatchingResult> records = new ArrayList<>();

        for (EvaluatedStartup item : evaluated) {

            Startup startup = item.startup();
            EligibilityResult eligibility = item.eligibility();
            PhaseDMatchResult score = item.score();

            StartupMatchingResult result = resultRepository
                    .findByProblemIdAndStartupId(problemId, startup.getId())
                    .orElseGet(StartupMatchingResult::new);

            result.setProblem(problem);
            result.setStartup(startup);
            result.setWeightConfiguration(weights);
            result.setEligibilityStatus(eligibility.eligibilityStatus());

            List<String> eligibilityReasons =
                    new ArrayList<>(eligibility.rejectionReasons());

            for (String reviewItem : eligibility.manualReviewItems()) {
                eligibilityReasons.add(
                        "MANUAL REVIEW REQUIRED: " + reviewItem);
            }

            result.setEligibilityReasons(objectMapper.valueToTree(eligibilityReasons));

            List<String> explanations =
                    new ArrayList<>(eligibility.compatibilityNotes());

            if (score != null) {
                explanations.addAll(score.explanations());

                result.setSemanticScore(score.semanticScore());
                result.setTechnologyScore(score.technologyScore());
                result.setDomainScore(score.domainScore());
                result.setExperienceScore(score.experienceScore());
                result.setBudgetScore(score.budgetScore());
                result.setOtherScore(score.otherScore());
                result.setOverallScore(score.overallScore());

                result.setRankingPosition(
                        rankingByStartup.get(startup.getId()));
            } else {
                result.setSemanticScore(null);
                result.setTechnologyScore(null);
                result.setDomainScore(null);
                result.setExperienceScore(null);
                result.setBudgetScore(null);
                result.setOtherScore(null);
                result.setOverallScore(null);
                result.setRankingPosition(null);
            }

            result.setMatchingExplanations(objectMapper.valueToTree(explanations));

            records.add(result);
            result.setEvaluatedAt(java.time.Instant.now());
        }

        resultRepository.saveAll(records);

        int eligibleCount = (int) evaluated.stream()
                .filter(item -> item.eligibility().eligible())
                .count();

        int ineligibleCount = evaluated.size() - eligibleCount;

        return new PersistenceSummary(
                problemId,
                evaluated.size(),
                eligibleCount,
                ineligibleCount,
                ranked.size()
        );
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to serialize Phase D matching data.",
                    exception);
        }
    }

    private record EvaluatedStartup(
            Startup startup,
            EligibilityResult eligibility,
            PhaseDMatchResult score
    ) {}

    public record PersistenceSummary(
            UUID problemId,
            int evaluatedCount,
            int eligibleCount,
            int ineligibleCount,
            int rankedCount
    ) {}
}