package com.project.platform.service;

import static org.junit.jupiter.api.Assertions.*;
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

class StartupMatchingServiceTest {

    private StartupRepository startupRepository;
    private StartupTechnologyRepository technologyRepository;
    private StartupProductRepository productRepository;
    private GovernmentProblemAiAnalysisRepository analysisRepository;

    private StartupMatchingService matchingService;

    private UUID problemId;

    @BeforeEach
    void setUp() {
        startupRepository = mock(StartupRepository.class);
        technologyRepository = mock(StartupTechnologyRepository.class);
        productRepository = mock(StartupProductRepository.class);
        analysisRepository = mock(GovernmentProblemAiAnalysisRepository.class);

        matchingService = new StartupMatchingService(
                startupRepository,
                technologyRepository,
                productRepository,
                analysisRepository
        );

        problemId = UUID.randomUUID();
    }

    @Test
    void shouldRankStronglyMatchingVerifiedStartupFirst() {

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

        assertEquals(
                100.0,
                results.get(0).getTechnologyScore()
        );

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

        GovernmentProblemAiAnalysis analysis =
                new GovernmentProblemAiAnalysis();

        analysis.setDomain("Water Management");
        analysis.setKeywords(List.of("Water Leakage"));
        analysis.setRequiredTechnologies(List.of("IoT Sensors"));
        analysis.setExpectedOutcomes(List.of("Reduce water wastage"));
        analysis.setTechnicalRequirements(List.of("Real-Time Monitoring"));

        when(analysisRepository.findByProblem_Id(problemId))
                .thenReturn(Optional.of(analysis));

        when(startupRepository.findByVerificationStatus("VERIFIED"))
                .thenReturn(List.of());

        List<StartupMatchResponse> results =
                matchingService.findMatches(problemId);

        assertTrue(results.isEmpty());

        verifyNoInteractions(technologyRepository, productRepository);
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