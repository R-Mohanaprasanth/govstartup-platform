package com.project.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "pilot_kpis")
public class PilotKpi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pilot_project_id", nullable = false)
    private PilotProject pilotProject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 50)
    private String unit;

    @Column(name = "baseline_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal baselineValue;

    @Column(name = "target_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal targetValue;

    @Column(nullable = false, length = 20)
    private String direction;

    @Column(name = "measurement_frequency", nullable = false, length = 20)
    private String measurementFrequency;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public PilotKpi() {}

    public UUID getId() { return id; }
    public PilotProject getPilotProject() { return pilotProject; }
    public void setPilotProject(PilotProject value) { this.pilotProject = value; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User value) { this.createdBy = value; }
    public String getName() { return name; }
    public void setName(String value) { this.name = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public String getUnit() { return unit; }
    public void setUnit(String value) { this.unit = value; }
    public BigDecimal getBaselineValue() { return baselineValue; }
    public void setBaselineValue(BigDecimal value) { this.baselineValue = value; }
    public BigDecimal getTargetValue() { return targetValue; }
    public void setTargetValue(BigDecimal value) { this.targetValue = value; }
    public String getDirection() { return direction; }
    public void setDirection(String value) { this.direction = value; }
    public String getMeasurementFrequency() { return measurementFrequency; }
    public void setMeasurementFrequency(String value) { this.measurementFrequency = value; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean value) { this.active = value; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant value) { this.createdAt = value; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant value) { this.updatedAt = value; }
}