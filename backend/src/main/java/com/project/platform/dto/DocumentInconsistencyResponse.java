package com.project.platform.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DocumentInconsistencyResponse {

    @NotNull
    @Size(max = 20)
    private List<@NotBlank @Size(max = 1000) String> inconsistencies;

    @NotNull
    @Size(max = 20)
    private List<@NotBlank @Size(max = 1000) String> missingInformation;

    @NotNull
    @Size(max = 20)
    private List<@NotBlank @Size(max = 1000) String> crossCheckWarnings;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer consistencyScore;

    @NotBlank
    @Size(max = 3000)
    private String assessmentSummary;

    public DocumentInconsistencyResponse() {}

    public List<String> getInconsistencies() {
        return inconsistencies;
    }

    public void setInconsistencies(List<String> value) {
        this.inconsistencies = value;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public void setMissingInformation(List<String> value) {
        this.missingInformation = value;
    }

    public List<String> getCrossCheckWarnings() {
        return crossCheckWarnings;
    }

    public void setCrossCheckWarnings(List<String> value) {
        this.crossCheckWarnings = value;
    }

    public Integer getConsistencyScore() {
        return consistencyScore;
    }

    public void setConsistencyScore(Integer value) {
        this.consistencyScore = value;
    }

    public String getAssessmentSummary() {
        return assessmentSummary;
    }

    public void setAssessmentSummary(String value) {
        this.assessmentSummary = value;
    }
}