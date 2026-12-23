package com.project.platform.dto;

public class AdminDashboardResponse {

    private long totalUsers;
    private long governmentDepartments;
    private long startups;
    private long pendingVerifications;
    private long totalProblems;

    public AdminDashboardResponse(
            long totalUsers,
            long governmentDepartments,
            long startups,
            long pendingVerifications,
            long totalProblems) {
        this.totalUsers = totalUsers;
        this.governmentDepartments = governmentDepartments;
        this.startups = startups;
        this.pendingVerifications = pendingVerifications;
        this.totalProblems = totalProblems;
    }

    public long getTotalUsers() { return totalUsers; }
    public long getGovernmentDepartments() { return governmentDepartments; }
    public long getStartups() { return startups; }
    public long getPendingVerifications() { return pendingVerifications; }
    public long getTotalProblems() { return totalProblems; }
}
