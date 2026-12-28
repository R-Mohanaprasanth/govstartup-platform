package com.project.platform.dto;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DocumentAiAnalysisResponse {

    @NotBlank
    @Size(max = 40)
    private String detectedDocumentType;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer classificationConfidence;

    @NotBlank
    @Size(max = 3000)
    private String documentSummary;

    @NotNull
    @Size(max = 25)
    private Map<
            @NotBlank @Size(max = 100) String,
            @NotBlank @Size(max = 1000) String> extractedInformation;

    @NotNull
    @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> missingInformation;

    @NotNull
    @Size(max = 10)
    private List<@NotBlank @Size(max = 1000) String> possibleInconsistencies;

    public DocumentAiAnalysisResponse() {}

    public String getDetectedDocumentType() {
        return detectedDocumentType;
    }

    public void setDetectedDocumentType(String value) {
        this.detectedDocumentType = value;
    }

    public Integer getClassificationConfidence() {
        return classificationConfidence;
    }

    public void setClassificationConfidence(Integer value) {
        this.classificationConfidence = value;
    }

    public String getDocumentSummary() {
        return documentSummary;
    }

    public void setDocumentSummary(String value) {
        this.documentSummary = value;
    }

    public Map<String, String> getExtractedInformation() {
        return extractedInformation;
    }

    public void setExtractedInformation(Map<String, String> value) {
        this.extractedInformation = value;
    }

    public List<String> getMissingInformation() {
        return missingInformation;
    }

    public void setMissingInformation(List<String> value) {
        this.missingInformation = value;
    }

    public List<String> getPossibleInconsistencies() {
        return possibleInconsistencies;
    }

    public void setPossibleInconsistencies(List<String> value) {
        this.possibleInconsistencies = value;
    }
}