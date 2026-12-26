package com.project.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;

@Entity
@Table(
    name = "startup_matching_results",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_startup_matching_problem",
        columnNames = {"problem_id", "startup_id"}
    )
)
public class StartupMatchingResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private GovernmentProblem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false)
    private Startup startup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weight_configuration_id")
    private MatchingWeightConfiguration weightConfiguration;

    @Column(name = "eligibility_status", nullable = false, length = 20)
    private String eligibilityStatus;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "eligibility_reasons", nullable = false, columnDefinition = "jsonb")
    private JsonNode eligibilityReasons = JsonNodeFactory.instance.arrayNode();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "matching_explanations", nullable = false, columnDefinition = "jsonb")
    private JsonNode matchingExplanations = JsonNodeFactory.instance.arrayNode();

    @Column(name = "semantic_score", precision = 5, scale = 2)
    private BigDecimal semanticScore;

    @Column(name = "technology_score", precision = 5, scale = 2)
    private BigDecimal technologyScore;

    @Column(name = "domain_score", precision = 5, scale = 2)
    private BigDecimal domainScore;

    @Column(name = "experience_score", precision = 5, scale = 2)
    private BigDecimal experienceScore;

    @Column(name = "budget_score", precision = 5, scale = 2)
    private BigDecimal budgetScore;

    @Column(name = "other_score", precision = 5, scale = 2)
    private BigDecimal otherScore;

    @Column(name = "overall_score", precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "ranking_position")
    private Integer rankingPosition;

    @Column(name = "evaluated_at", nullable = false)
    private Instant evaluatedAt;

    public StartupMatchingResult() {}

    public UUID getId() { return id; }
    public GovernmentProblem getProblem() { return problem; }
    public void setProblem(GovernmentProblem problem) { this.problem = problem; }
    public Startup getStartup() { return startup; }
    public void setStartup(Startup startup) { this.startup = startup; }
    public MatchingWeightConfiguration getWeightConfiguration() { return weightConfiguration; }
    public void setWeightConfiguration(MatchingWeightConfiguration weightConfiguration) { this.weightConfiguration = weightConfiguration; }
    public String getEligibilityStatus() { return eligibilityStatus; }
    public void setEligibilityStatus(String eligibilityStatus) { this.eligibilityStatus = eligibilityStatus; }
    public JsonNode getEligibilityReasons() { return eligibilityReasons; }
    public void setEligibilityReasons(JsonNode eligibilityReasons) { this.eligibilityReasons = eligibilityReasons; }
    public JsonNode getMatchingExplanations() { return matchingExplanations; }
    public void setMatchingExplanations(JsonNode matchingExplanations) { this.matchingExplanations = matchingExplanations; }
    public BigDecimal getSemanticScore() { return semanticScore; }
    public void setSemanticScore(BigDecimal semanticScore) { this.semanticScore = semanticScore; }
    public BigDecimal getTechnologyScore() { return technologyScore; }
    public void setTechnologyScore(BigDecimal technologyScore) { this.technologyScore = technologyScore; }
    public BigDecimal getDomainScore() { return domainScore; }
    public void setDomainScore(BigDecimal domainScore) { this.domainScore = domainScore; }
    public BigDecimal getExperienceScore() { return experienceScore; }
    public void setExperienceScore(BigDecimal experienceScore) { this.experienceScore = experienceScore; }
    public BigDecimal getBudgetScore() { return budgetScore; }
    public void setBudgetScore(BigDecimal budgetScore) { this.budgetScore = budgetScore; }
    public BigDecimal getOtherScore() { return otherScore; }
    public void setOtherScore(BigDecimal otherScore) { this.otherScore = otherScore; }
    public BigDecimal getOverallScore() { return overallScore; }
    public void setOverallScore(BigDecimal overallScore) { this.overallScore = overallScore; }
    public Integer getRankingPosition() { return rankingPosition; }
    public void setRankingPosition(Integer rankingPosition) { this.rankingPosition = rankingPosition; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(Instant evaluatedAt) { this.evaluatedAt = evaluatedAt; }
}
