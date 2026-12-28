package com.project.platform.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "pilot_milestone_status_history")
public class PilotMilestoneStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "milestone_id", nullable = false)
    private PilotMilestone milestone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_user_id", nullable = false)
    private User changedBy;

    @Column(name = "previous_status", length = 25)
    private String previousStatus;

    @Column(name = "new_status", nullable = false, length = 25)
    private String newStatus;

    @Column(name = "previous_completion_percentage")
    private Integer previousCompletionPercentage;

    @Column(name = "new_completion_percentage", nullable = false)
    private Integer newCompletionPercentage;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public PilotMilestoneStatusHistory() {}

    public UUID getId() { return id; }
    public PilotMilestone getMilestone() { return milestone; }
    public void setMilestone(PilotMilestone value) { this.milestone = value; }
    public User getChangedBy() { return changedBy; }
    public void setChangedBy(User value) { this.changedBy = value; }
    public String getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(String value) { this.previousStatus = value; }
    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String value) { this.newStatus = value; }
    public Integer getPreviousCompletionPercentage() { return previousCompletionPercentage; }
    public void setPreviousCompletionPercentage(Integer value) { this.previousCompletionPercentage = value; }
    public Integer getNewCompletionPercentage() { return newCompletionPercentage; }
    public void setNewCompletionPercentage(Integer value) { this.newCompletionPercentage = value; }
    public String getComments() { return comments; }
    public void setComments(String value) { this.comments = value; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant value) { this.createdAt = value; }
}