package com.project.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "pilot_kpi_measurement_history")
public class PilotKpiMeasurementHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "measurement_id", nullable = false)
    private PilotKpiMeasurement measurement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_user_id", nullable = false)
    private User changedBy;

    @Column(name = "previous_value", precision = 15, scale = 4)
    private BigDecimal previousValue;

    @Column(name = "new_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal newValue;

    @Column(name = "previous_status", length = 25)
    private String previousStatus;

    @Column(name = "new_status", nullable = false, length = 25)
    private String newStatus;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public PilotKpiMeasurementHistory() {}

    public UUID getId() { return id; }
    public PilotKpiMeasurement getMeasurement() { return measurement; }
    public void setMeasurement(PilotKpiMeasurement value) { this.measurement = value; }
    public User getChangedBy() { return changedBy; }
    public void setChangedBy(User value) { this.changedBy = value; }
    public BigDecimal getPreviousValue() { return previousValue; }
    public void setPreviousValue(BigDecimal value) { this.previousValue = value; }
    public BigDecimal getNewValue() { return newValue; }
    public void setNewValue(BigDecimal value) { this.newValue = value; }
    public String getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(String value) { this.previousStatus = value; }
    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String value) { this.newStatus = value; }
    public String getComments() { return comments; }
    public void setComments(String value) { this.comments = value; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant value) { this.createdAt = value; }
}