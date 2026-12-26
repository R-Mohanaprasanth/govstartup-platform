package com.project.platform.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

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

class StartupMatchingServiceTest {

    private StartupRepository startupRepository;
    private StartupTechnologyRepository technologyRepository;
    private StartupProductRepository productRepository;
    private GovernmentProblemAiAnalysisRepository analysisRepository;
    private SemanticEmbeddingService embeddingService;

    private StartupMatchingService matchingService;

    private UUID problemId;

    @BeforeEach
    void setUp() {
        startupRepository = mock(StartupRepository.class);
        technologyRepository = mock(StartupTechnologyRepository.class);
        productRepository = mock(StartupProductRepository.class);
        analysisRepository = mock(GovernmentProblemAiAnalysisRepository.class);
        embeddingService = mock(SemanticEmbeddingService.class);

        when(embeddingService.searchVerifiedStartups(
                anyString(), isNull(), eq(100)))
                .thenReturn(List.of());

        matchingService = new StartupMatchingService(
                startupRepository,
                technologyRepository,
                productRepository,
                analysisRepository,
                embeddingService
        );

        problemId = UUID.randomUUID();
    }

    @Test
    void shouldRankStronglyMatchingVerifiedStartupFirst() {

        GovernmentProblemAiAnalysis analysis = createAnalysis();

        when(analysisRepository.findByProblem_Id(problemId))
                .thenReturn(Optional.of(analysis));

        Startup strongStartup = createStartup(
                "AquaSense Technologies",
                "Water Management and Artificial Intelligence",
                "AI-powered water leakage detection and real-time monitoring solutions."
        );

        Startup weakStartup = createStartup(
                "RetailTech Solutions",
                "Retail",
                "General retail business software."
        );

        when(startupRepository.findByVerificationStatus("VERIFIED"))
                .thenReturn(List.of(weakStartup, strongStartup));

        when(technologyRepository.findByStartup_VerificationStatus("VERIFIED"))
                .thenReturn(List.of(
                        createTechnology(strongStartup, "IoT Sensors"),
                        createTechnology(strongStartup, "Machine Learning")
                ));

        when(productRepository.findByStartup_VerificationStatus("VERIFIED"))
                .thenReturn(List.of(
                        createProduct(
                                strongStartup,
                                "AquaGuard Pipeline Monitoring",
                                "Water leakage detection, real-time monitoring, "
                                + "water wastage reduction and maintenance alerts."
                        )
                ));

        List<StartupMatchResponse> results =
                matchingService.findMatches(problemId);

        assertEquals(2, results.size());

        assertEquals(
                "AquaSense Technologies",
                results.get(0).getStartupName()
        );

        assertTrue(
                results.get(0).getOverallScore()
                        > results.get(1).getOverallScore()
        );

        assertEquals(100.0, results.get(0).getTechnologyScore());

        assertFalse(results.get(0).getMatchedTechnologies().isEmpty());
        assertFalse(results.get(0).getMatchedKeywords().isEmpty());
        assertFalse(results.get(0).getReasons().isEmpty());

        verify(startupRepository)
                .findByVerificationStatus("VERIFIED");

        verify(technologyRepository)
                .findByStartup_VerificationStatus("VERIFIED");

        verify(productRepository)
                .findByStartup_VerificationStatus("VERIFIED");
    }

    @Test
    void shouldReturnEmptyListWhenNoVerifiedStartupsExist() {

        GovernmentProblemAiAnalysis analysis = createAnalysis();

        when(analysisRepository.findByProblem_Id(problemId))
                .thenReturn(Optional.of(analysis));

        when(startupRepository.findByVerificationStatus("VERIFIED"))
                .thenReturn(List.of());

        List<StartupMatchResponse> results =
                matchingService.findMatches(problemId);

        assertTrue(results.isEmpty());

        verifyNoInteractions(technologyRepository, productRepository);
        verifyNoInteractions(embeddingService);
    }

    @Test
    void shouldFailWhenProblemHasNoAiAnalysis() {

        when(analysisRepository.findByProblem_Id(problemId))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> matchingService.findMatches(problemId)
        );

        assertTrue(exception.getMessage().contains("AI analysis not found"));
    }

    @Test
    void shouldAddSemanticScoreWithoutChangingPhaseBOverallScore() {

        GovernmentProblemAiAnalysis analysis = createAnalysis();

        when(analysisRepository.findByProblem_Id(problemId))
                .thenReturn(Optional.of(analysis));

        Startup startup = createStartup(
                "AquaSense Technologies",
                "Water Management",
                "AI-powered water monitoring solutions."
        );

        when(startupRepository.findByVerificationStatus("VERIFIED"))
                .thenReturn(List.of(startup));

        StartupProduct product = createProduct(
                startup,
                "AquaGuard",
                "Smart water monitoring and leakage detection."
        );

        UUID productId = UUID.randomUUID();

        ReflectionTestUtils.setField(product, "id", productId);

        when(technologyRepository.findByStartup_VerificationStatus("VERIFIED"))
                .thenReturn(List.of());

        when(productRepository.findByStartup_VerificationStatus("VERIFIED"))
                .thenReturn(List.of(product));

        when(embeddingService.searchVerifiedStartups(
                anyString(), isNull(), eq(100)))
                .thenReturn(List.of(
                        new SemanticSearchResult(
                                productId,
                                "STARTUP_PRODUCT",
                                "Smart water monitoring and leakage detection",
                                0.85
                        )
                ));

        List<StartupMatchResponse> results =
                matchingService.findMatches(problemId);

        assertEquals(1, results.size());

        StartupMatchResponse result = results.get(0);

        assertEquals(85.0, result.getSemanticScore());

        // Phase B formula: 0.40T + 0.30K + 0.20P + 0.10D
        double expectedPhaseBScore =
                result.getTechnologyScore() * 0.40
                + result.getKeywordScore() * 0.30
                + result.getProductScore() * 0.20
                + result.getSectorScore() * 0.10;

        assertEquals(
                Math.round(expectedPhaseBScore * 100.0) / 100.0,
                result.getOverallScore()
        );

        assertTrue(
                result.getReasons().stream()
                        .anyMatch(reason -> reason.contains("Semantic similarity"))
        );
    }

    @Test
    void shouldContinuePhaseBMatchingWhenSemanticSearchFails() {

        GovernmentProblemAiAnalysis analysis = createAnalysis();

        when(analysisRepository.findByProblem_Id(problemId))
                .thenReturn(Optional.of(analysis));

        Startup startup = createStartup(
                "AquaSense Technologies",
                "Water Management",
                "AI-powered water leakage detection."
        );

        when(startupRepository.findByVerificationStatus("VERIFIED"))
                .thenReturn(List.of(startup));

        when(technologyRepository.findByStartup_VerificationStatus("VERIFIED"))
                .thenReturn(List.of());

        when(productRepository.findByStartup_VerificationStatus("VERIFIED"))
                .thenReturn(List.of());

        when(embeddingService.searchVerifiedStartups(
                anyString(), isNull(), eq(100)))
                .thenThrow(new RuntimeException("Embedding service unavailable"));

        List<StartupMatchResponse> results =
                matchingService.findMatches(problemId);

        assertEquals(1, results.size());
        assertEquals(0.0, results.get(0).getSemanticScore());
        assertNotNull(results.get(0).getOverallScore());
    }

    private GovernmentProblemAiAnalysis createAnalysis() {

        GovernmentProblemAiAnalysis analysis =
                new GovernmentProblemAiAnalysis();

        analysis.setDomain("Water Management");
        analysis.setKeywords(List.of(
                "Water Leakage",
                "Real-Time Monitoring"
        ));
        analysis.setRequiredTechnologies(List.of(
                "IoT Sensors",
                "Machine Learning"
        ));
        analysis.setExpectedOutcomes(List.of(
                "Reduce water wastage"
        ));
        analysis.setTechnicalRequirements(List.of(
                "Alert systems for maintenance teams"
        ));

        return analysis;
    }

    private Startup createStartup(
            String name,
            String sector,
            String description) {

        Startup startup = new Startup();

        ReflectionTestUtils.setField(
                startup, "id", UUID.randomUUID()
        );

        startup.setName(name);
        startup.setSector(sector);
        startup.setDescription(description);
        startup.setVerificationStatus("VERIFIED");

        return startup;
    }

    private StartupTechnology createTechnology(
            Startup startup,
            String technologyName) {

        StartupTechnology technology = new StartupTechnology();
        technology.setStartup(startup);
        technology.setTechnologyName(technologyName);

        return technology;
    }

    private StartupProduct createProduct(
            Startup startup,
            String name,
            String description) {

        StartupProduct product = new StartupProduct();

        product.setStartup(startup);
        product.setName(name);
        product.setDescription(description);
        product.setStage("PROTOTYPE");

        return product;
    }
}
