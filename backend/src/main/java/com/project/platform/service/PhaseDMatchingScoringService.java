package com.project.platform.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.GovernmentProblem;
import com.project.platform.entity.GovernmentProblemAiAnalysis;
import com.project.platform.entity.MatchingWeightConfiguration;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupExperience;
import com.project.platform.entity.StartupProduct;
import com.project.platform.entity.StartupTechnology;
import com.project.platform.repository.GovernmentProblemAiAnalysisRepository;
import com.project.platform.repository.GovernmentProblemRepository;
import com.project.platform.repository.MatchingWeightConfigurationRepository;
import com.project.platform.repository.StartupExperienceRepository;
import com.project.platform.repository.StartupProductRepository;
import com.project.platform.repository.StartupRepository;
import com.project.platform.repository.StartupTechnologyRepository;
import com.project.platform.semantic.dto.SemanticSearchResult;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@Service
@Transactional(readOnly = true)
public class PhaseDMatchingScoringService {

    private final GovernmentProblemRepository problemRepository;
    private final GovernmentProblemAiAnalysisRepository analysisRepository;
    private final StartupRepository startupRepository;
    private final StartupTechnologyRepository technologyRepository;
    private final StartupProductRepository productRepository;
    private final StartupExperienceRepository experienceRepository;
    private final MatchingWeightConfigurationRepository weightRepository;
    private final StartupEligibilityService eligibilityService;
    private final SemanticEmbeddingService embeddingService;

    public PhaseDMatchingScoringService(
            GovernmentProblemRepository problemRepository,
            GovernmentProblemAiAnalysisRepository analysisRepository,
            StartupRepository startupRepository,
            StartupTechnologyRepository technologyRepository,
            StartupProductRepository productRepository,
            StartupExperienceRepository experienceRepository,
            MatchingWeightConfigurationRepository weightRepository,
            StartupEligibilityService eligibilityService,
            SemanticEmbeddingService embeddingService) {

        this.problemRepository = problemRepository;
        this.analysisRepository = analysisRepository;
        this.startupRepository = startupRepository;
        this.technologyRepository = technologyRepository;
        this.productRepository = productRepository;
        this.experienceRepository = experienceRepository;
        this.weightRepository = weightRepository;
        this.eligibilityService = eligibilityService;
        this.embeddingService = embeddingService;
    }

    public List<PhaseDMatchResult> scoreAllStartups(UUID problemId) {

        GovernmentProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Government problem not found."));

        GovernmentProblemAiAnalysis analysis = analysisRepository
                .findByProblem_Id(problemId)
                .orElseThrow(() -> new IllegalStateException(
                        "AI analysis not found. Analyze the government problem first."));

        MatchingWeightConfiguration weights = weightRepository.findByActiveTrue()
                .orElseThrow(() -> new IllegalStateException(
                        "No active Phase D matching weight configuration exists."));

        // Score every startup for comparison. Eligibility is evaluated separately.
        List<Startup> startupsToScore = startupRepository.findAll();

        if (startupsToScore.isEmpty()) {
            return List.of();
        }

        List<UUID> startupIds = startupsToScore.stream()
                .map(Startup::getId)
                .toList();

        List<StartupTechnology> technologies =
                technologyRepository.findAll();

        List<StartupProduct> products =
                productRepository.findAll();

        List<StartupExperience> experiences =
                experienceRepository.findByStartupIdIn(startupIds);

        Map<UUID, List<StartupTechnology>> technologiesByStartup =
                technologies.stream().collect(Collectors.groupingBy(
                        item -> item.getStartup().getId()));

        Map<UUID, List<StartupProduct>> productsByStartup =
                products.stream().collect(Collectors.groupingBy(
                        item -> item.getStartup().getId()));

        Map<UUID, List<StartupExperience>> experiencesByStartup =
                experiences.stream().collect(Collectors.groupingBy(
                        item -> item.getStartup().getId()));

        Map<UUID, Double> semanticScores = calculateSemanticScores(
                analysis, technologies, products, startupIds);

        List<PhaseDMatchResult> results = new ArrayList<>();

        for (Startup startup : startupsToScore) {

            List<StartupTechnology> startupTechnologies =
                    technologiesByStartup.getOrDefault(startup.getId(), List.of());

            List<StartupProduct> startupProducts =
                    productsByStartup.getOrDefault(startup.getId(), List.of());

            List<StartupExperience> startupExperiences =
                    experiencesByStartup.getOrDefault(startup.getId(), List.of());

            double semantic = semanticScores.getOrDefault(startup.getId(), 0.0);

            double technology = calculateTechnologyScore(
                    analysis.getRequiredTechnologies(), startupTechnologies);

            double domain = calculateDomainScore(
                    analysis.getDomain(), problem.getDomain(), startup.getSector());

            double experience = calculateExperienceScore(
                    analysis, startupExperiences);

            double budget = calculateBudgetScore(startup, problem);

            double other = calculateOtherScore(startup);

            BigDecimal overall = calculateOverallScore(
                    semantic, technology, domain, experience, budget, other, weights);

            List<String> explanations = new ArrayList<>();
            explanations.add("Semantic similarity: " + round(semantic) + "%.");
            explanations.add("Technology compatibility: " + round(technology) + "%.");
            explanations.add("Industry/domain compatibility: " + round(domain) + "%.");
            explanations.add("Experience and past-project relevance: " + round(experience) + "%.");
            explanations.add("Budget compatibility: " + round(budget) + "%.");
            explanations.add("Other profile factors: " + round(other) + "%.");

            results.add(new PhaseDMatchResult(
                    startup.getId(),
                    startup.getName(),
                    decimal(semantic),
                    decimal(technology),
                    decimal(domain),
                    decimal(experience),
                    decimal(budget),
                    decimal(other),
                    overall,
                    explanations
            ));
        }

        return results;
    }

    private Map<UUID, Double> calculateSemanticScores(
            GovernmentProblemAiAnalysis analysis,
            List<StartupTechnology> technologies,
            List<StartupProduct> products,
            List<UUID> eligibleStartupIds) {

        String query = buildQuery(analysis);

        if (query.isBlank()) {
            return Map.of();
        }

        Map<UUID, UUID> ownerByEntityId = new HashMap<>();

        products.forEach(product ->
                ownerByEntityId.put(product.getId(), product.getStartup().getId()));

        technologies.forEach(technology ->
                ownerByEntityId.put(technology.getId(), technology.getStartup().getId()));

        try {
            List<SemanticSearchResult> matches =
                    embeddingService.searchVerifiedStartupsForStartupIds(query, null, 100, eligibleStartupIds);

            Map<UUID, Double> scores = new HashMap<>();

            for (SemanticSearchResult match : matches) {
                UUID startupId = ownerByEntityId.get(match.entityId());

                if (startupId != null) {
                    double similarity = Math.max(
                            0, Math.min(100, match.similarity() * 100));

                    scores.merge(startupId, similarity, Math::max);
                }
            }

            return scores;

        } catch (RuntimeException exception) {
            // Phase D remains usable when the semantic service is unavailable.
            return Map.of();
        }
    }

    private String buildQuery(GovernmentProblemAiAnalysis analysis) {
        List<String> parts = new ArrayList<>();
        add(parts, analysis.getDomain());
        addAll(parts, analysis.getKeywords());
        addAll(parts, analysis.getRequiredTechnologies());
        addAll(parts, analysis.getExpectedOutcomes());
        addAll(parts, analysis.getTechnicalRequirements());
        return String.join(". ", parts);
    }

    private double calculateTechnologyScore(
            List<String> required,
            List<StartupTechnology> available) {

        if (required == null || required.isEmpty()) {
            return 100;
        }

        List<String> names = available.stream()
                .map(StartupTechnology::getTechnologyName)
                .filter(PhaseDMatchingScoringService::hasText)
                .toList();

        long matched = required.stream()
                .filter(PhaseDMatchingScoringService::hasText)
                .distinct()
                .filter(item -> names.stream().anyMatch(name -> similar(item, name)))
                .count();

        long total = required.stream()
                .filter(PhaseDMatchingScoringService::hasText)
                .distinct()
                .count();

        return total == 0 ? 100 : matched * 100.0 / total;
    }

    private double calculateDomainScore(
            String analysisDomain,
            String problemDomain,
            String startupSector) {

        String domain = hasText(analysisDomain) ? analysisDomain : problemDomain;

        if (!hasText(domain) || !hasText(startupSector)) {
            return 0;
        }

        String first = normalize(domain);
        String second = normalize(startupSector);

        if (first.equals(second) || first.contains(second) || second.contains(first)) {
            return 100;
        }

        Set<String> domainWords = words(first);
        Set<String> sectorWords = words(second);

        if (domainWords.isEmpty()) {
            return 0;
        }

        Set<String> common = new HashSet<>(domainWords);
        common.retainAll(sectorWords);

        return common.size() * 100.0 / domainWords.size();
    }

    private double calculateExperienceScore(
            GovernmentProblemAiAnalysis analysis,
            List<StartupExperience> experiences) {

        if (experiences.isEmpty()) {
            return 0;
        }

        Set<String> requirements = new HashSet<>();
        addWords(requirements, analysis.getDomain());
        addWords(requirements, analysis.getKeywords());
        addWords(requirements, analysis.getRequiredTechnologies());
        addWords(requirements, analysis.getExpectedOutcomes());

        if (requirements.isEmpty()) {
            return 0;
        }

        String experienceText = experiences.stream()
                .map(item -> String.join(" ",
                        safe(item.getProjectName()),
                        safe(item.getDescription()),
                        safe(item.getDomain())))
                .collect(Collectors.joining(" "));

        Set<String> matched = new HashSet<>(requirements);
        matched.retainAll(words(normalize(experienceText)));

        return matched.size() * 100.0 / requirements.size();
    }

    private double calculateBudgetScore(Startup startup, GovernmentProblem problem) {

        BigDecimal problemMin = problem.getBudgetMin();
        BigDecimal problemMax = problem.getBudgetMax();
        BigDecimal startupMin = startup.getProjectBudgetMin();
        BigDecimal startupMax = startup.getProjectBudgetMax();

        if (problemMin == null && problemMax == null) {
            return 100;
        }

        if (startupMin == null && startupMax == null) {
            return 0;
        }

        // Reject clearly non-overlapping budget ranges.
        if (problemMax != null && startupMin != null
                && startupMin.compareTo(problemMax) > 0) {
            return 0;
        }

        if (problemMin != null && startupMax != null
                && startupMax.compareTo(problemMin) < 0) {
            return 0;
        }

        // An unbounded range cannot produce a meaningful overlap percentage.
        // If the ranges do not conflict, treat them as compatible.
        if (problemMin == null || problemMax == null
                || startupMin == null || startupMax == null) {
            return 100;
        }

        BigDecimal overlapMin = startupMin.max(problemMin);
        BigDecimal overlapMax = startupMax.min(problemMax);

        if (overlapMax.compareTo(overlapMin) < 0) {
            return 0;
        }

        BigDecimal problemRange = problemMax.subtract(problemMin);

        if (problemRange.compareTo(BigDecimal.ZERO) == 0) {
            return 100;
        }

        return overlapMax.subtract(overlapMin)
                .multiply(BigDecimal.valueOf(100))
                .divide(problemRange, 4, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private double calculateOtherScore(Startup startup) {
        int available = 0;

        if (hasText(startup.getDpiitNumber())) available++;
        if (startup.getFoundedYear() != null) available++;
        if (startup.getTeamSize() != null && startup.getTeamSize() > 0) available++;

        return available * 100.0 / 3.0;
    }

    private BigDecimal calculateOverallScore(
            double semantic,
            double technology,
            double domain,
            double experience,
            double budget,
            double other,
            MatchingWeightConfiguration weights) {

        BigDecimal score =
                BigDecimal.valueOf(semantic).multiply(weights.getSemanticWeight())
                .add(BigDecimal.valueOf(technology).multiply(weights.getTechnologyWeight()))
                .add(BigDecimal.valueOf(domain).multiply(weights.getDomainWeight()))
                .add(BigDecimal.valueOf(experience).multiply(weights.getExperienceWeight()))
                .add(BigDecimal.valueOf(budget).multiply(weights.getBudgetWeight()))
                .add(BigDecimal.valueOf(other).multiply(weights.getOtherWeight()));

        return score.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static boolean similar(String first, String second) {
        String a = normalize(first);
        String b = normalize(second);
        return !a.isBlank() && !b.isBlank()
                && (a.equals(b) || a.contains(b) || b.contains(a));
    }

    private static String normalize(String value) {
        return safe(value).toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ").trim()
                .replaceAll("\\s+", " ");
    }

    private static Set<String> words(String value) {
        return java.util.Arrays.stream(value.split("\\s+"))
                .filter(word -> word.length() > 2)
                .collect(Collectors.toSet());
    }

    private static void addWords(Set<String> target, String value) {
        target.addAll(words(normalize(value)));
    }

    private static void addWords(Set<String> target, List<String> values) {
        if (values != null) {
            values.stream().filter(PhaseDMatchingScoringService::hasText)
                    .forEach(value -> addWords(target, value));
        }
    }

    private static void add(List<String> target, String value) {
        if (hasText(value)) target.add(value.trim());
    }

    private static void addAll(List<String> target, List<String> values) {
        if (values != null) values.stream()
                .filter(PhaseDMatchingScoringService::hasText)
                .map(String::trim).forEach(target::add);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    public record PhaseDMatchResult(
            UUID startupId,
            String startupName,
            BigDecimal semanticScore,
            BigDecimal technologyScore,
            BigDecimal domainScore,
            BigDecimal experienceScore,
            BigDecimal budgetScore,
            BigDecimal otherScore,
            BigDecimal overallScore,
            List<String> explanations
    ) {}
}