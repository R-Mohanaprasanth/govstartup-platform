package com.project.platform.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProposalAiAnalysisResponse {

    @NotBlank
    @Size(max = 5000)
    private String summary;

    @NotNull @Min(0) @Max(100)
    private Integer problemAlignmentScore;

    @NotNull @Min(0) @Max(100)
    private Integer technicalFeasibilityScore;

    @NotNull @Min(0) @Max(100)
    private Integer budgetAssessmentScore;

    @NotNull @Min(0) @Max(100)
    private Integer timelineAssessmentScore;

    @NotNull @Min(0) @Max(100)
    private Integer overallScore;

    @NotNull @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> strengths;

    @NotNull @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> weaknesses;

    @NotNull @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> implementationRisks;

    @NotNull @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> missingInformation;

    @NotNull @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> recommendations;

    public ProposalAiAnalysisResponse() {}

    public String getSummary() { return summary; }
    public void setSummary(String value) { this.summary = value; }
    public Integer getProblemAlignmentScore() { return problemAlignmentScore; }
    public void setProblemAlignmentScore(Integer value) { this.problemAlignmentScore = value; }
    public Integer getTechnicalFeasibilityScore() { return technicalFeasibilityScore; }
    public void setTechnicalFeasibilityScore(Integer value) { this.technicalFeasibilityScore = value; }
    public Integer getBudgetAssessmentScore() { return budgetAssessmentScore; }
    public void setBudgetAssessmentScore(Integer value) { this.budgetAssessmentScore = value; }
    public Integer getTimelineAssessmentScore() { return timelineAssessmentScore; }
    public void setTimelineAssessmentScore(Integer value) { this.timelineAssessmentScore = value; }
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer value) { this.overallScore = value; }
    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> value) { this.strengths = value; }
    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> value) { this.weaknesses = value; }
    public List<String> getImplementationRisks() { return implementationRisks; }
    public void setImplementationRisks(List<String> value) { this.implementationRisks = value; }
    public List<String> getMissingInformation() { return missingInformation; }
    public void setMissingInformation(List<String> value) { this.missingInformation = value; }
    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> value) { this.recommendations = value; }
}