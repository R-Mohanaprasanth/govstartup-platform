package com.project.platform.dto;

import java.util.Map;

public class AdminDashboardResponse {
    private long totalUsers;
    private long governmentDepartments;
    private long startups;
    private long pendingVerifications;
    private long totalProblems;
    private long totalProposals;
    private long totalPilotProjects;

    private Map<String, Long> organizationVerificationStats;
    private Map<String, Long> problemStatusStats;
    private Map<String, Long> proposalStatusStats;
    private Map<String, Long> pilotStatusStats;
    private Map<String, Long> milestoneStatusStats;
    private Map<String, Long> kpiStats;

    public AdminDashboardResponse(
            long totalUsers,
            long governmentDepartments,
            long startups,
            long pendingVerifications,
            long totalProblems,
            long totalProposals,
            long totalPilotProjects,
            Map<String, Long> organizationVerificationStats,
            Map<String, Long> problemStatusStats,
            Map<String, Long> proposalStatusStats,
            Map<String, Long> pilotStatusStats,
            Map<String, Long> milestoneStatusStats,
            Map<String, Long> kpiStats) {

        this.totalUsers = totalUsers;
        this.governmentDepartments = governmentDepartments;
        this.startups = startups;
        this.pendingVerifications = pendingVerifications;
        this.totalProblems = totalProblems;
        this.totalProposals = totalProposals;
        this.totalPilotProjects = totalPilotProjects;
        this.organizationVerificationStats = organizationVerificationStats;
        this.problemStatusStats = problemStatusStats;
        this.proposalStatusStats = proposalStatusStats;
        this.pilotStatusStats = pilotStatusStats;
        this.milestoneStatusStats = milestoneStatusStats;
        this.kpiStats = kpiStats;
    }

    public long getTotalUsers() { return totalUsers; }
    public long getGovernmentDepartments() { return governmentDepartments; }
    public long getStartups() { return startups; }
    public long getPendingVerifications() { return pendingVerifications; }
    public long getTotalProblems() { return totalProblems; }
    public long getTotalProposals() { return totalProposals; }
    public long getTotalPilotProjects() { return totalPilotProjects; }

    public Map<String, Long> getOrganizationVerificationStats() { return organizationVerificationStats; }
    public Map<String, Long> getProblemStatusStats() { return problemStatusStats; }
    public Map<String, Long> getProposalStatusStats() { return proposalStatusStats; }
    public Map<String, Long> getPilotStatusStats() { return pilotStatusStats; }
    public Map<String, Long> getMilestoneStatusStats() { return milestoneStatusStats; }
    public Map<String, Long> getKpiStats() { return kpiStats; }
}
