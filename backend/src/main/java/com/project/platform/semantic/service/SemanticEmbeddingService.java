
package com.project.platform.semantic.service;

import java.util.UUID;
import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.project.platform.semantic.repository.SemanticEmbeddingRepository;

@Service
public class SemanticEmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final SemanticEmbeddingRepository embeddingRepository;

    public SemanticEmbeddingService(
            EmbeddingModel embeddingModel,
            SemanticEmbeddingRepository embeddingRepository) {

        this.embeddingModel = embeddingModel;
        this.embeddingRepository = embeddingRepository;
    }

    public void generateAndSave(
            String entityType,
            UUID entityId,
            String sourceText) {

        if (!StringUtils.hasText(sourceText)) {
            throw new IllegalArgumentException(
                    "Source text cannot be empty"
            );
        }

        float[] embedding = embeddingModel.embed(sourceText);

        if (embedding == null) {
            throw new IllegalStateException(
                    "The embedding model returned no embedding"
            );
        }

        embeddingRepository.saveOrUpdate(
                entityType,
                entityId,
                sourceText.trim(),
                embedding
        );
    }

    public boolean hasEmbedding(String entityType, UUID entityId) {
        return embeddingRepository.exists(entityType, entityId);
    }

    public void deleteEmbedding(String entityType, UUID entityId) {
        embeddingRepository.delete(entityType, entityId);
    }

    public int countEmbeddings(String entityType) {
        return embeddingRepository.countByType(entityType);
    }

    public java.util.List<com.project.platform.semantic.dto.SemanticSearchResult> searchVerifiedStartups(
            String queryText,
            String entityType,
            int limit) {

        if (!StringUtils.hasText(queryText)) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty"
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100"
            );
        }

        float[] queryEmbedding = embeddingModel.embed(queryText.trim());

        if (queryEmbedding == null) {
            throw new IllegalStateException(
                    "The embedding model returned no embedding"
            );
        }

        return embeddingRepository.searchVerifiedStartupSimilar(
                queryEmbedding,
                entityType,
                limit
        );
    }

    // Phase D: Semantic search restricted to eligible startup IDs.
    public List<com.project.platform.semantic.dto.SemanticSearchResult> searchVerifiedStartupsForStartupIds(
            String queryText,
            String entityType,
            int limit,
            List<UUID> startupIds) {

        if (!StringUtils.hasText(queryText)) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty"
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100"
            );
        }

        if (startupIds == null || startupIds.isEmpty()) {
            return List.of();
        }

        float[] queryEmbedding = embeddingModel.embed(queryText.trim());

        if (queryEmbedding == null) {
            throw new IllegalStateException(
                    "The embedding model returned no embedding"
            );
        }

        return embeddingRepository.searchVerifiedStartupSimilarForStartupIds(
                queryEmbedding,
                entityType,
                limit,
                startupIds
        );
    }
    public java.util.List<com.project.platform.semantic.dto.SemanticSearchResult> searchSimilar(
            String queryText,
            String entityType,
            int limit) {

        if (!StringUtils.hasText(queryText)) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty"
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100"
            );
        }

        float[] queryEmbedding = embeddingModel.embed(queryText.trim());

        if (queryEmbedding == null) {
            throw new IllegalStateException(
                    "The embedding model returned no embedding"
            );
        }

        return embeddingRepository.searchSimilar(
                queryEmbedding,
                entityType,
                limit
        );
    }
}
