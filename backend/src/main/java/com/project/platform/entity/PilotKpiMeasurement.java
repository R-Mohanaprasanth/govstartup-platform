package com.project.platform.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "pilot_kpi_measurements")
public class PilotKpiMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_id", nullable = false)
    private PilotKpi kpi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_user_id", nullable = false)
    private User submittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private User reviewedBy;

    @Column(name = "measured_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal measuredValue;

    @Column(name = "measurement_date", nullable = false)
    private LocalDate measurementDate;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(nullable = false, length = 25)
    private String status = "SUBMITTED";

    @Column(name = "review_comments", columnDefinition = "TEXT")
    private String reviewComments;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public PilotKpiMeasurement() {}

    public UUID getId() { return id; }
    public PilotKpi getKpi() { return kpi; }
    public void setKpi(PilotKpi value) { this.kpi = value; }
    public User getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(User value) { this.submittedBy = value; }
    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User value) { this.reviewedBy = value; }
    public BigDecimal getMeasuredValue() { return measuredValue; }
    public void setMeasuredValue(BigDecimal value) { this.measuredValue = value; }
    public LocalDate getMeasurementDate() { return measurementDate; }
    public void setMeasurementDate(LocalDate value) { this.measurementDate = value; }
    public String getComments() { return comments; }
    public void setComments(String value) { this.comments = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { this.status = value; }
    public String getReviewComments() { return reviewComments; }
    public void setReviewComments(String value) { this.reviewComments = value; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant value) { this.reviewedAt = value; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant value) { this.createdAt = value; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant value) { this.updatedAt = value; }
}