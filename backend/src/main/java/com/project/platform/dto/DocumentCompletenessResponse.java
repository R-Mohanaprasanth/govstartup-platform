package com.project.platform.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DocumentCompletenessResponse {

    @NotNull
    @Min(0)
    @Max(100)
    private Integer completenessScore;

    @NotBlank
    @Size(max = 30)
    private String completenessStatus;

    @NotNull
    @Size(max = 20)
    private List<@NotBlank @Size(max = 500) String> informationFound;

    @NotNull
    @Size(max = 20)
    private List<@NotBlank @Size(max = 500) String> missingInformation;

    @NotNull
    @Size(max = 20)
    private List<@NotBlank @Size(max = 500) String> unverifiableInformation;

    @NotNull
    @Size(max = 3000)
    private String assessmentSummary;

    public DocumentCompletenessResponse() {}

    public Integer getCompletenessScore() {
        return completenessScore;
    }

    public void setCompletenessScore(Integer value) {
        this.completenessScore = value;
    }

    public String getCompletenessStatus() {
        return completenessStatus;
    }

    public void setCompletenessStatus(String value) {
        this.completenessStatus = value;
    }

    public List<String> getInformationFound() {
        return informationFound;
    }

    public void setInformationFound(List<String> value) {
        this.informationFound = value;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public void setMissingInformation(List<String> value) {
        this.missingInformation = value;
    }

    public List<String> getUnverifiableInformation() {
        return unverifiableInformation;
    }

    public void setUnverifiableInformation(List<String> value) {
        this.unverifiableInformation = value;
    }

    public String getAssessmentSummary() {
        return assessmentSummary;
    }

    public void setAssessmentSummary(String value) {
        this.assessmentSummary = value;
    }
}