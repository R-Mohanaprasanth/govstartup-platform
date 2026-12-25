package com.project.platform.semantic.dto;

public record SemanticBackfillResponse(
    int processed,
    String message
) {}