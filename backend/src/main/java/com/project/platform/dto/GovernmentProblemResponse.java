package com.project.platform.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class GovernmentProblemResponse {

    private UUID id;
    private String title;
    private String description;
    private String domain;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private LocalDate deadline;
    private String status;
    private UUID departmentId;

    public GovernmentProblemResponse(
            UUID id, String title, String description, String domain,
            BigDecimal budgetMin, BigDecimal budgetMax,
            LocalDate deadline, String status, UUID departmentId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.domain = domain;
        this.budgetMin = budgetMin;
        this.budgetMax = budgetMax;
        this.deadline = deadline;
        this.status = status;
        this.departmentId = departmentId;
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDomain() { return domain; }
    public BigDecimal getBudgetMin() { return budgetMin; }
    public BigDecimal getBudgetMax() { return budgetMax; }
    public LocalDate getDeadline() { return deadline; }
    public String getStatus() { return status; }
    public UUID getDepartmentId() { return departmentId; }
}