package com.project.platform.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.project.platform.dto.ProblemAnalysisResponse;

@SpringBootTest
class ProblemAnalysisServiceIntegrationTest {

    @Autowired
    private ProblemAnalysisService problemAnalysisService;

    @Test
    void shouldAnalyzeGovernmentProblemUsingOllama() {

        ProblemAnalysisResponse result =
                problemAnalysisService.analyzeProblem(
                        "AI-Based Crop Disease Detection",
                        "Develop a system that uses crop leaf images "
                        + "to identify plant diseases early and help "
                        + "farmers reduce crop losses."
                );

        assertNotNull(result);
        assertNotNull(result.getDomain());
        assertFalse(result.getDomain().isBlank());
        assertFalse(result.getKeywords().isEmpty());
        assertFalse(result.getRequiredTechnologies().isEmpty());
        assertFalse(result.getExpectedOutcomes().isEmpty());
        assertFalse(result.getTechnicalRequirements().isEmpty());
    }
}