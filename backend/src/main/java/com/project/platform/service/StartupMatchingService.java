package com.project.platform.service;

import java.util.ArrayList;
import java.util.Comparator;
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

import com.project.platform.dto.StartupMatchResponse;
import com.project.platform.entity.GovernmentProblemAiAnalysis;
import com.project.platform.entity.Startup;
import com.project.platform.entity.StartupProduct;
import com.project.platform.entity.StartupTechnology;
import com.project.platform.repository.GovernmentProblemAiAnalysisRepository;
import com.project.platform.repository.StartupProductRepository;
import com.project.platform.repository.StartupRepository;
import com.project.platform.repository.StartupTechnologyRepository;
import com.project.platform.semantic.dto.SemanticSearchResult;
import com.project.platform.semantic.service.SemanticEmbeddingService;

@Service
public class StartupMatchingService {

    private static final double TECHNOLOGY_WEIGHT = 0.40;
    private static final double KEYWORD_WEIGHT = 0.30;
    private static final double PRODUCT_WEIGHT = 0.20;
    private static final double SECTOR_WEIGHT = 0.10;

    private static final int SEMANTIC_SEARCH_LIMIT = 100;

    private final StartupRepository startupRepository;
    private final StartupTechnologyRepository technologyRepository;
    private final StartupProductRepository productRepository;
    private final GovernmentProblemAiAnalysisRepository analysisRepository;
    private final SemanticEmbeddingService embeddingService;

    public StartupMatchingService(
            StartupRepository startupRepository,
            StartupTechnologyRepository technologyRepository,
            StartupProductRepository productRepository,
            GovernmentProblemAiAnalysisRepository analysisRepository,
            SemanticEmbeddingService embeddingService) {

        this.startupRepository = startupRepository;
        this.technologyRepository = technologyRepository;
        this.productRepository = productRepository;
        this.analysisRepository = analysisRepository;
        this.embeddingService = embeddingService;
    }

    @Transactional(readOnly = true)
    public List<StartupMatchResponse> findMatches(UUID problemId) {

        GovernmentProblemAiAnalysis analysis = analysisRepository
                .findByProblem_Id(problemId)
                .orElseThrow(() -> new IllegalStateException(
                        "AI analysis not found. Analyze the government problem first."));

        List<Startup> verifiedStartups =
                startupRepository.findByVerificationStatus("VERIFIED");

        if (verifiedStartups.isEmpty()) {
            return List.of();
        }

        List<StartupTechnology> allTechnologies =
                technologyRepository.findByStartup_VerificationStatus("VERIFIED");

        List<StartupProduct> allProducts =
                productRepository.findByStartup_VerificationStatus("VERIFIED");

        Map<UUID, List<StartupTechnology>> technologiesByStartup =
                allTechnologies.stream().collect(Collectors.groupingBy(
                        technology -> technology.getStartup().getId()));

        Map<UUID, List<StartupProduct>> productsByStartup =
                allProducts.stream().collect(Collectors.groupingBy(
                        product -> product.getStartup().getId()));

        Map<UUID, Double> semanticScores = calculateSemanticScores(
                analysis, allTechnologies, allProducts);

        List<StartupMatchResponse> results = new ArrayList<>();

        for (Startup startup : verifiedStartups) {

            List<StartupTechnology> technologies =
                    technologiesByStartup.getOrDefault(startup.getId(), List.of());

            List<StartupProduct> products =
                    productsByStartup.getOrDefault(startup.getId(), List.of());

            double semanticScore =
                    semanticScores.getOrDefault(startup.getId(), 0.0);

            StartupMatchResponse response = calculateMatch(
                    startup,
                    technologies,
                    products,
                    analysis,
                    semanticScore
            );

            results.add(response);
        }

        results.sort(
                Comparator.comparingDouble(StartupMatchResponse::getOverallScore)
                        .reversed()
                        .thenComparing(StartupMatchResponse::getStartupName));

        return results;
    }

    private Map<UUID, Double> calculateSemanticScores(
            GovernmentProblemAiAnalysis analysis,
            List<StartupTechnology> technologies,
            List<StartupProduct> products) {

        String queryText = buildSemanticQuery(analysis);

        if (queryText.isBlank()) {
            return Map.of();
        }

        Map<UUID, UUID> ownerByEntityId = new HashMap<>();

        for (StartupProduct product : products) {
            ownerByEntityId.put(product.getId(), product.getStartup().getId());
        }

        for (StartupTechnology technology : technologies) {
            ownerByEntityId.put(technology.getId(), technology.getStartup().getId());
        }

        try {
            List<SemanticSearchResult> semanticResults =
                    embeddingService.searchVerifiedStartups(
                            queryText,
                            null,
                            SEMANTIC_SEARCH_LIMIT
                    );

            Map<UUID, Double> scoresByStartup = new HashMap<>();

            for (SemanticSearchResult result : semanticResults) {

                UUID startupId = ownerByEntityId.get(result.entityId());

                if (startupId == null) {
                    continue;
                }

                double similarity = Math.max(
                        0.0,
                        Math.min(100.0, result.similarity() * 100.0)
                );

                scoresByStartup.merge(
                        startupId,
                        similarity,
                        Math::max
                );
            }

            return scoresByStartup;

        } catch (RuntimeException exception) {
            // Semantic search is additive. Its failure must not disable Phase B matching.
            return Map.of();
        }
    }

    private String buildSemanticQuery(
            GovernmentProblemAiAnalysis analysis) {

        List<String> parts = new ArrayList<>();

        addIfPresent(parts, analysis.getDomain());
        addAllIfPresent(parts, analysis.getKeywords());
        addAllIfPresent(parts, analysis.getRequiredTechnologies());
        addAllIfPresent(parts, analysis.getExpectedOutcomes());
        addAllIfPresent(parts, analysis.getTechnicalRequirements());

        return String.join(". ", parts);
    }

    private void addIfPresent(List<String> parts, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(value.trim());
        }
    }

    private void addAllIfPresent(
            List<String> parts,
            List<String> values) {

        if (values != null) {
            values.stream()
                    .filter(value -> value != null && !value.isBlank())
                    .map(String::trim)
                    .forEach(parts::add);
        }
    }

    private StartupMatchResponse calculateMatch(
            Startup startup,
            List<StartupTechnology> technologies,
            List<StartupProduct> products,
            GovernmentProblemAiAnalysis analysis,
            double semanticScore) {

        List<String> requiredTechnologies = safeList(
                analysis.getRequiredTechnologies());

        List<String> keywords = safeList(analysis.getKeywords());

        List<String> outcomes = safeList(analysis.getExpectedOutcomes());

        List<String> technicalRequirements = safeList(
                analysis.getTechnicalRequirements());

        List<String> registeredTechnologies = technologies.stream()
                .map(StartupTechnology::getTechnologyName)
                .filter(value -> value != null && !value.isBlank())
                .toList();

        String productText = products.stream()
                .map(product -> product.getName() + " "
                        + product.getDescription())
                .collect(Collectors.joining(" "));

        String startupText = startup.getDescription() + " "
                + startup.getSector();

        List<String> matchedTechnologies = requiredTechnologies.stream()
                .filter(required -> registeredTechnologies.stream()
                        .anyMatch(registered -> isSimilar(required, registered)))
                .distinct()
                .toList();

        List<String> matchedKeywords = keywords.stream()
                .filter(keyword -> containsTerm(startupText, keyword))
                .distinct()
                .toList();

        double technologyScore = coverageScore(
                requiredTechnologies, matchedTechnologies);

        double keywordScore = coverageScore(
                keywords, matchedKeywords);

        List<String> productSignals = new ArrayList<>();
        productSignals.addAll(keywords);
        productSignals.addAll(outcomes);
        productSignals.addAll(technicalRequirements);

        List<String> matchedProductSignals = productSignals.stream()
                .filter(signal -> containsTerm(productText, signal))
                .distinct()
                .toList();

        double productScore = coverageScore(
                productSignals.stream().distinct().toList(),
                matchedProductSignals);

        double sectorScore = calculateSectorScore(
                analysis.getDomain(), startup.getSector());

        // Phase B formula remains unchanged.
        double overallScore = roundScore(
                technologyScore * TECHNOLOGY_WEIGHT
                + keywordScore * KEYWORD_WEIGHT
                + productScore * PRODUCT_WEIGHT
                + sectorScore * SECTOR_WEIGHT);

        List<String> reasons = new ArrayList<>();

        if (!matchedTechnologies.isEmpty()) {
            reasons.add("Technology compatibility: "
                    + String.join(", ", matchedTechnologies));
        }

        if (!matchedKeywords.isEmpty()) {
            reasons.add("Relevant startup keywords: "
                    + String.join(", ", matchedKeywords));
        }

        if (!matchedProductSignals.isEmpty()) {
            reasons.add("Relevant product capabilities: "
                    + String.join(", ", matchedProductSignals));
        }

        if (sectorScore > 0) {
            reasons.add("Sector alignment with government problem domain.");
        }

        if (semanticScore > 0) {
            reasons.add("Semantic similarity with government requirements: "
                    + roundScore(semanticScore) + "%.");
        }

        if (reasons.isEmpty()) {
            reasons.add("No direct matching signals were found in the available startup profile.");
        }

        StartupMatchResponse response = new StartupMatchResponse();

        response.setStartupId(startup.getId());
        response.setStartupName(startup.getName());
        response.setSector(startup.getSector());

        response.setTechnologyScore(roundScore(technologyScore));
        response.setKeywordScore(roundScore(keywordScore));
        response.setProductScore(roundScore(productScore));
        response.setSectorScore(roundScore(sectorScore));
        response.setSemanticScore(roundScore(semanticScore));
        response.setOverallScore(overallScore);

        response.setMatchedTechnologies(matchedTechnologies);
        response.setMatchedKeywords(matchedKeywords);
        response.setReasons(reasons);

        return response;
    }

    private double calculateSectorScore(String domain, String sector) {

        if (domain == null || sector == null
                || domain.isBlank() || sector.isBlank()) {
            return 0;
        }

        String normalizedDomain = normalize(domain);
        String normalizedSector = normalize(sector);

        if (normalizedDomain.equals(normalizedSector)
                || normalizedDomain.contains(normalizedSector)
                || normalizedSector.contains(normalizedDomain)) {
            return 100;
        }

        Set<String> domainWords = meaningfulWords(normalizedDomain);
        Set<String> sectorWords = meaningfulWords(normalizedSector);

        if (domainWords.isEmpty()) {
            return 0;
        }

        Set<String> commonWords = new HashSet<>(domainWords);
        commonWords.retainAll(sectorWords);

        return (double) commonWords.size() / domainWords.size() * 100;
    }

    private double coverageScore(
            List<String> expected,
            List<String> matched) {

        if (expected == null || expected.isEmpty()) {
            return 0;
        }

        return (double) matched.size() / expected.size() * 100;
    }

    private boolean isSimilar(String first, String second) {

        String normalizedFirst = normalize(first);
        String normalizedSecond = normalize(second);

        return normalizedFirst.equals(normalizedSecond)
                || normalizedFirst.contains(normalizedSecond)
                || normalizedSecond.contains(normalizedFirst);
    }

    private boolean containsTerm(String text, String term) {

        if (text == null || term == null || term.isBlank()) {
            return false;
        }

        String normalizedText = normalize(text);
        String normalizedTerm = normalize(term);

        if (normalizedText.contains(normalizedTerm)) {
            return true;
        }

        Set<String> termWords = meaningfulWords(normalizedTerm);

        if (termWords.isEmpty()) {
            return false;
        }

        Set<String> textWords = meaningfulWords(normalizedText);

        return textWords.containsAll(termWords);
    }

    private Set<String> meaningfulWords(String value) {

        Set<String> stopWords = Set.of(
                "and", "or", "the", "for", "with", "from",
                "using", "based", "system", "solution", "technology");

        return java.util.Arrays.stream(value.split("\\s+"))
                .filter(word -> word.length() > 2)
                .filter(word -> !stopWords.contains(word))
                .collect(Collectors.toSet());
    }

    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : values;
    }

    private double roundScore(double score) {
        return Math.round(score * 100.0) / 100.0;
    }
}
