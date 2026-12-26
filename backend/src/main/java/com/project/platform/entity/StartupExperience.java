package com.project.platform.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "startup_experiences")
public class StartupExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false)
    private Startup startup;

    @Column(name = "project_name", nullable = false, length = 200)
    private String projectName;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 150)
    private String domain;

    @Column(name = "client_name", length = 200)
    private String clientName;

    @Column(name = "completion_year")
    private Short completionYear;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    public StartupExperience() {}

    public UUID getId() { return id; }
    public Startup getStartup() { return startup; }
    public void setStartup(Startup startup) { this.startup = startup; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public Short getCompletionYear() { return completionYear; }
    public void setCompletionYear(Short completionYear) { this.completionYear = completionYear; }
    public Instant getCreatedAt() { return createdAt; }
}