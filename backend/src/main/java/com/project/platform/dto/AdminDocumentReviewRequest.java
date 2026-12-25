package com.project.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AdminDocumentReviewRequest {

    @NotBlank(message = "Verification status is required.")
    @Pattern(
        regexp = "(?i)^(PENDING|VERIFIED|REJECTED)$",
        message = "Status must be PENDING, VERIFIED, or REJECTED."
    )
    private String status;

    @Size(max = 2000, message = "Remarks cannot exceed 2000 characters.")
    private String remarks;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}