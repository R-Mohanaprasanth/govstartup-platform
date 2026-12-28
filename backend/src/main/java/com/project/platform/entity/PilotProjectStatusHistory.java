package com.project.platform.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "pilot_project_status_history")
public class PilotProjectStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pilot_project_id", nullable = false)
    private PilotProject pilotProject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_user_id", nullable = false)
    private User changedBy;

    @Column(name = "previous_status", length = 20)
    private String previousStatus;

    @Column(name = "new_status", nullable = false, length = 20)
    private String newStatus;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public PilotProjectStatusHistory() {}

    public UUID getId() { return id; }
    public PilotProject getPilotProject() { return pilotProject; }
    public void setPilotProject(PilotProject value) { this.pilotProject = value; }
    public User getChangedBy() { return changedBy; }
    public void setChangedBy(User value) { this.changedBy = value; }
    public String getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(String value) { this.previousStatus = value; }
    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String value) { this.newStatus = value; }
    public String getComments() { return comments; }
    public void setComments(String value) { this.comments = value; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant value) { this.createdAt = value; }
}