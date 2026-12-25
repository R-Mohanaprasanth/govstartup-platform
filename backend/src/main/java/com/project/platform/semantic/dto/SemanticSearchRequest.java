package com.project.platform.semantic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SemanticSearchRequest(

        @NotBlank(message = "Search query is required")
        @Size(max = 1000, message = "Search query cannot exceed 1000 characters")
        String query,

        @Pattern(regexp = "STARTUP_PRODUCT|STARTUP_TECHNOLOGY", message = "Entity type must be STARTUP_PRODUCT or STARTUP_TECHNOLOGY")
        String entityType,

        @Min(value = 1, message = "Limit must be at least 1")
        @Max(value = 100, message = "Limit cannot exceed 100")
        Integer limit

) {
}
