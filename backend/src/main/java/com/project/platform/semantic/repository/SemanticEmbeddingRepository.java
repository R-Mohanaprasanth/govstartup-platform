
package com.project.platform.semantic.repository;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SemanticEmbeddingRepository {

    private static final int EXPECTED_DIMENSIONS = 768;

    private static final List<String> ALLOWED_ENTITY_TYPES = List.of(
            "GOVERNMENT_PROBLEM",
            "STARTUP_PRODUCT",
            "STARTUP_TECHNOLOGY"
    );

    private final JdbcTemplate jdbcTemplate;

    public SemanticEmbeddingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveOrUpdate(
            String entityType,
            UUID entityId,
            String sourceText,
            float[] embedding) {

        validate(entityType, entityId, sourceText, embedding);

        String sql = """
                INSERT INTO semantic_embeddings (
                    entity_type,
                    entity_id,
                    source_text,
                    embedding,
                    updated_at
                )
                VALUES (?, ?, ?, CAST(? AS vector), CURRENT_TIMESTAMP)
                ON CONFLICT (entity_type, entity_id)
                DO UPDATE SET
                    source_text = EXCLUDED.source_text,
                    embedding = EXCLUDED.embedding,
                    updated_at = CURRENT_TIMESTAMP
                """;

        jdbcTemplate.update(
                sql,
                entityType,
                entityId,
                sourceText,
                toVectorString(embedding)
        );
    }

    public boolean exists(String entityType, UUID entityId) {
        Boolean exists = jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1
                    FROM semantic_embeddings
                    WHERE entity_type = ?
                      AND entity_id = ?
                )
                """,
                Boolean.class,
                entityType,
                entityId
        );

        return Boolean.TRUE.equals(exists);
    }

    public void delete(String entityType, UUID entityId) {
        jdbcTemplate.update(
                """
                DELETE FROM semantic_embeddings
                WHERE entity_type = ?
                  AND entity_id = ?
                """,
                entityType,
                entityId
        );
    }

    public int countByType(String entityType) {
        Integer count = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM semantic_embeddings
                WHERE entity_type = ?
                """,
                Integer.class,
                entityType
        );

        return count == null ? 0 : count;
    }

    public List<String> findStoredSourceTexts(String entityType) {
        return jdbcTemplate.queryForList(
                """
                SELECT source_text
                FROM semantic_embeddings
                WHERE entity_type = ?
                ORDER BY created_at
                """,
                String.class,
                entityType
        );
    }

    public List<com.project.platform.semantic.dto.SemanticSearchResult> searchSimilar(
            float[] queryEmbedding,
            String entityType,
            int limit) {

        if (queryEmbedding == null ||
                queryEmbedding.length != EXPECTED_DIMENSIONS) {
            throw new IllegalArgumentException(
                    "Query embedding must contain exactly 768 dimensions"
            );
        }

        if (entityType != null &&
                !ALLOWED_ENTITY_TYPES.contains(entityType)) {
            throw new IllegalArgumentException(
                    "Unsupported semantic entity type: " + entityType
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100"
            );
        }

        for (float value : queryEmbedding) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Query embedding contains an invalid numeric value"
                );
            }
        }

        String sql = """
                SELECT entity_id, entity_type, source_text,
                       1 - (embedding <=> CAST(? AS vector)) AS similarity
                FROM semantic_embeddings
                WHERE (? IS NULL OR entity_type = ?)
                ORDER BY embedding <=> CAST(? AS vector)
                LIMIT ?
                """;

        String vector = toVectorString(queryEmbedding);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new com.project.platform.semantic.dto.SemanticSearchResult(
                        rs.getObject("entity_id", UUID.class),
                        rs.getString("entity_type"),
                        rs.getString("source_text"),
                        rs.getDouble("similarity")
                ),
                vector,
                entityType,
                entityType,
                vector,
                limit
        );
    }
    public List<com.project.platform.semantic.dto.SemanticSearchResult> searchVerifiedStartupSimilar(
            float[] queryEmbedding,
            String entityType,
            int limit) {

        if (queryEmbedding == null || queryEmbedding.length != EXPECTED_DIMENSIONS) {
            throw new IllegalArgumentException(
                    "Query embedding must contain exactly 768 dimensions"
            );
        }

        if (entityType != null &&
                !List.of("STARTUP_PRODUCT", "STARTUP_TECHNOLOGY").contains(entityType)) {
            throw new IllegalArgumentException(
                    "Only startup products and technologies can be searched"
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100"
            );
        }

        for (float value : queryEmbedding) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Query embedding contains an invalid numeric value"
                );
            }
        }

        String sql = """
                SELECT e.entity_id, e.entity_type, e.source_text,
                       1 - (e.embedding <=> CAST(? AS vector)) AS similarity
                FROM semantic_embeddings e
                WHERE (? = 'ALL' OR e.entity_type = ?)
                  AND (
                      (
                          e.entity_type = 'STARTUP_PRODUCT'
                          AND EXISTS (
                              SELECT 1
                              FROM startup_products sp
                              JOIN startups s ON s.id = sp.startup_id
                              WHERE sp.id = e.entity_id
                                AND s.verification_status = 'VERIFIED'
                          )
                      )
                      OR
                      (
                          e.entity_type = 'STARTUP_TECHNOLOGY'
                          AND EXISTS (
                              SELECT 1
                              FROM startup_technologies st
                              JOIN startups s ON s.id = st.startup_id
                              WHERE st.id = e.entity_id
                                AND s.verification_status = 'VERIFIED'
                          )
                      )
                  )
                ORDER BY e.embedding <=> CAST(? AS vector)
                LIMIT ?
                """;

        String vector = toVectorString(queryEmbedding);
        String selectedType = entityType == null ? "ALL" : entityType;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new com.project.platform.semantic.dto.SemanticSearchResult(
                        rs.getObject("entity_id", UUID.class),
                        rs.getString("entity_type"),
                        rs.getString("source_text"),
                        rs.getDouble("similarity")
                ),
                vector,
                selectedType,
                selectedType,
                vector,
                limit
        );
    }

    // Phase D: Search semantic embeddings only for eligible startup IDs.
    public List<com.project.platform.semantic.dto.SemanticSearchResult> searchVerifiedStartupSimilarForStartupIds(
            float[] queryEmbedding,
            String entityType,
            int limit,
            List<UUID> startupIds) {

        if (queryEmbedding == null || queryEmbedding.length != EXPECTED_DIMENSIONS) {
            throw new IllegalArgumentException(
                    "Query embedding must contain exactly 768 dimensions"
            );
        }

        if (entityType != null &&
                !List.of("STARTUP_PRODUCT", "STARTUP_TECHNOLOGY").contains(entityType)) {
            throw new IllegalArgumentException(
                    "Only startup products and technologies can be searched"
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100"
            );
        }

        if (startupIds == null || startupIds.isEmpty() || startupIds.contains(null)) {
            return List.of();
        }

        for (float value : queryEmbedding) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Query embedding contains an invalid numeric value"
                );
            }
        }

        List<UUID> ids = startupIds.stream().distinct().toList();
        String placeholders = String.join(
                ",",
                Collections.nCopies(ids.size(), "?")
        );

        String sql = """
                SELECT e.entity_id, e.entity_type, e.source_text,
                       1 - (e.embedding <=> CAST(? AS vector)) AS similarity
                FROM semantic_embeddings e
                WHERE (? = 'ALL' OR e.entity_type = ?)
                  AND (
                      (
                          e.entity_type = 'STARTUP_PRODUCT'
                          AND EXISTS (
                              SELECT 1
                              FROM startup_products sp
                              JOIN startups s ON s.id = sp.startup_id
                              WHERE sp.id = e.entity_id
                                AND s.verification_status = 'VERIFIED'
                                AND s.id IN (%s)
                          )
                      )
                      OR
                      (
                          e.entity_type = 'STARTUP_TECHNOLOGY'
                          AND EXISTS (
                              SELECT 1
                              FROM startup_technologies st
                              JOIN startups s ON s.id = st.startup_id
                              WHERE st.id = e.entity_id
                                AND s.verification_status = 'VERIFIED'
                                AND s.id IN (%s)
                          )
                      )
                  )
                ORDER BY e.embedding <=> CAST(? AS vector)
                LIMIT ?
                """.formatted(placeholders, placeholders);

        String vector = toVectorString(queryEmbedding);
        String selectedType = entityType == null ? "ALL" : entityType;

        List<Object> parameters = new ArrayList<>();
        parameters.add(vector);
        parameters.add(selectedType);
        parameters.add(selectedType);
        parameters.addAll(ids);
        parameters.addAll(ids);
        parameters.add(vector);
        parameters.add(limit);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new com.project.platform.semantic.dto.SemanticSearchResult(
                        rs.getObject("entity_id", UUID.class),
                        rs.getString("entity_type"),
                        rs.getString("source_text"),
                        rs.getDouble("similarity")
                ),
                parameters.toArray()
        );
    }
    private void validate(
            String entityType,
            UUID entityId,
            String sourceText,
            float[] embedding) {

        if (entityType == null ||
                !ALLOWED_ENTITY_TYPES.contains(entityType)) {
            throw new IllegalArgumentException(
                    "Unsupported semantic entity type: " + entityType
            );
        }

        if (entityId == null) {
            throw new IllegalArgumentException(
                    "Entity ID cannot be null"
            );
        }

        if (sourceText == null || sourceText.isBlank()) {
            throw new IllegalArgumentException(
                    "Source text cannot be empty"
            );
        }

        if (embedding == null ||
                embedding.length != EXPECTED_DIMENSIONS) {
            throw new IllegalArgumentException(
                    "Embedding must contain exactly "
                            + EXPECTED_DIMENSIONS + " dimensions"
            );
        }

        for (float value : embedding) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Embedding contains an invalid numeric value"
                );
            }
        }
    }

    private String toVectorString(float[] embedding) {
        StringBuilder vector = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                vector.append(",");
            }
            vector.append(embedding[i]);
        }
        vector.append("]");
        return vector.toString();
    }
}

