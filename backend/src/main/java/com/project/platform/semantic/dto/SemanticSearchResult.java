package com.project.platform.semantic.dto;

import java.util.UUID;

public record SemanticSearchResult(
        UUID entityId,
        String entityType,
        String sourceText,
        double similarity
) {
}
