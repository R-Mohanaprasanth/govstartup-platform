package com.project.platform.entity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "government_problem_ai_analyses")
public class GovernmentProblemAiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false, unique = true)
    private GovernmentProblem problem;

    @Column(nullable = false, length = 100)
    private String domain;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<String> keywords;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "required_technologies", nullable = false, columnDefinition = "jsonb")
    private List<String> requiredTechnologies;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "expected_outcomes", nullable = false, columnDefinition = "jsonb")
    private List<String> expectedOutcomes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "technical_requirements", nullable = false, columnDefinition = "jsonb")
    private List<String> technicalRequirements;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    public GovernmentProblemAiAnalysis() {}

    public UUID getId() { return id; }

    public GovernmentProblem getProblem() { return problem; }
    public void setProblem(GovernmentProblem problem) { this.problem = problem; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }

    public List<String> getRequiredTechnologies() { return requiredTechnologies; }
    public void setRequiredTechnologies(List<String> requiredTechnologies) {
        this.requiredTechnologies = requiredTechnologies;
    }

    public List<String> getExpectedOutcomes() { return expectedOutcomes; }
    public void setExpectedOutcomes(List<String> expectedOutcomes) {
        this.expectedOutcomes = expectedOutcomes;
    }

    public List<String> getTechnicalRequirements() { return technicalRequirements; }
    public void setTechnicalRequirements(List<String> technicalRequirements) {
        this.technicalRequirements = technicalRequirements;
    }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}