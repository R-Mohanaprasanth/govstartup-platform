package com.project.platform.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public class ProblemAnalysisResponse {

    @NotBlank
    @Size(max = 100)
    private String domain;

    @NotEmpty
    @Size(max = 20)
    private List<@NotBlank String> keywords;

    @NotEmpty
    @Size(max = 20)
    private List<@NotBlank String> requiredTechnologies;

    @NotEmpty
    @Size(max = 20)
    private List<@NotBlank String> expectedOutcomes;

    @NotEmpty
    @Size(max = 20)
    private List<@NotBlank String> technicalRequirements;

    public ProblemAnalysisResponse() {}

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public List<String> getRequiredTechnologies() {
        return requiredTechnologies;
    }

    public void setRequiredTechnologies(List<String> requiredTechnologies) {
        this.requiredTechnologies = requiredTechnologies;
    }

    public List<String> getExpectedOutcomes() {
        return expectedOutcomes;
    }

    public void setExpectedOutcomes(List<String> expectedOutcomes) {
        this.expectedOutcomes = expectedOutcomes;
    }

    public List<String> getTechnicalRequirements() {
        return technicalRequirements;
    }

    public void setTechnicalRequirements(List<String> technicalRequirements) {
        this.technicalRequirements = technicalRequirements;
    }
}