package com.project.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "matching_weight_configurations")
public class MatchingWeightConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "configuration_name", nullable = false, length = 100)
    private String configurationName;

    @Column(name = "semantic_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal semanticWeight = new BigDecimal("0.3500");

    @Column(name = "technology_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal technologyWeight = new BigDecimal("0.2500");

    @Column(name = "domain_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal domainWeight = new BigDecimal("0.1500");

    @Column(name = "experience_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal experienceWeight = new BigDecimal("0.1000");

    @Column(name = "budget_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal budgetWeight = new BigDecimal("0.1000");

    @Column(name = "other_weight", nullable = false, precision = 5, scale = 4)
    private BigDecimal otherWeight = new BigDecimal("0.0500");

    @Column(nullable = false)
    private Boolean active = false;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    public MatchingWeightConfiguration() {}

    public UUID getId() { return id; }
    public String getConfigurationName() { return configurationName; }
    public void setConfigurationName(String configurationName) { this.configurationName = configurationName; }
    public BigDecimal getSemanticWeight() { return semanticWeight; }
    public void setSemanticWeight(BigDecimal semanticWeight) { this.semanticWeight = semanticWeight; }
    public BigDecimal getTechnologyWeight() { return technologyWeight; }
    public void setTechnologyWeight(BigDecimal technologyWeight) { this.technologyWeight = technologyWeight; }
    public BigDecimal getDomainWeight() { return domainWeight; }
    public void setDomainWeight(BigDecimal domainWeight) { this.domainWeight = domainWeight; }
    public BigDecimal getExperienceWeight() { return experienceWeight; }
    public void setExperienceWeight(BigDecimal experienceWeight) { this.experienceWeight = experienceWeight; }
    public BigDecimal getBudgetWeight() { return budgetWeight; }
    public void setBudgetWeight(BigDecimal budgetWeight) { this.budgetWeight = budgetWeight; }
    public BigDecimal getOtherWeight() { return otherWeight; }
    public void setOtherWeight(BigDecimal otherWeight) { this.otherWeight = otherWeight; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
