package com.project.platform.dto;

import java.util.List;
import java.util.UUID;

public class StartupMatchResponse {

    private UUID startupId;
    private String startupName;
    private String sector;

    private double overallScore;
    private double technologyScore;
    private double keywordScore;
    private double productScore;
    private double sectorScore;
    private double semanticScore;

    private List<String> matchedTechnologies;
    private List<String> matchedKeywords;
    private List<String> reasons;

    public StartupMatchResponse() {}

    public UUID getStartupId() { return startupId; }
    public void setStartupId(UUID startupId) { this.startupId = startupId; }

    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public double getOverallScore() { return overallScore; }
    public void setOverallScore(double overallScore) { this.overallScore = overallScore; }

    public double getTechnologyScore() { return technologyScore; }
    public void setTechnologyScore(double technologyScore) { this.technologyScore = technologyScore; }

    public double getKeywordScore() { return keywordScore; }
    public void setKeywordScore(double keywordScore) { this.keywordScore = keywordScore; }

    public double getProductScore() { return productScore; }
    public void setProductScore(double productScore) { this.productScore = productScore; }

    public double getSectorScore() { return sectorScore; }
    public void setSectorScore(double sectorScore) { this.sectorScore = sectorScore; }

    public double getSemanticScore() { return semanticScore; }
    public void setSemanticScore(double semanticScore) { this.semanticScore = semanticScore; }

    public List<String> getMatchedTechnologies() { return matchedTechnologies; }
    public void setMatchedTechnologies(List<String> matchedTechnologies) { this.matchedTechnologies = matchedTechnologies; }

    public List<String> getMatchedKeywords() { return matchedKeywords; }
    public void setMatchedKeywords(List<String> matchedKeywords) { this.matchedKeywords = matchedKeywords; }

    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
}
