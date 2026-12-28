package com.project.platform.entity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;

@Entity
@Table(name = "proposal_ai_analyses")
public class ProposalAiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposal_id", nullable = false)
    private Proposal proposal;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "problem_alignment_score", nullable = false)
    private Integer problemAlignmentScore;

    @Column(name = "technical_feasibility_score", nullable = false)
    private Integer technicalFeasibilityScore;

    @Column(name = "budget_assessment_score", nullable = false)
    private Integer budgetAssessmentScore;

    @Column(name = "timeline_assessment_score", nullable = false)
    private Integer timelineAssessmentScore;

    @Column(name = "overall_score", nullable = false)
    private Integer overallScore;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<String> strengths;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<String> weaknesses;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "implementation_risks", nullable = false, columnDefinition = "jsonb")
    private List<String> implementationRisks;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "missing_information", nullable = false, columnDefinition = "jsonb")
    private List<String> missingInformation;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<String> recommendations;

    @Column(name = "model_name", nullable = false, length = 100)
    private String modelName;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    public ProposalAiAnalysis() {}

    public UUID getId() { return id; }
    public Proposal getProposal() { return proposal; }
    public void setProposal(Proposal proposal) { this.proposal = proposal; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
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
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public Instant getCreatedAt() { return createdAt; }
}
