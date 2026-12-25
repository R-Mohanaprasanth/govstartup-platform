
-- Phase C: Semantic embedding storage
-- Supports government problems, startup products, and startup technologies.

CREATE TABLE semantic_embeddings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    entity_type VARCHAR(40) NOT NULL,
    entity_id UUID NOT NULL,

    source_text TEXT NOT NULL,

    embedding VECTOR(768) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_semantic_embeddings_entity_type
        CHECK (
            entity_type IN (
                'GOVERNMENT_PROBLEM',
                'STARTUP_PRODUCT',
                'STARTUP_TECHNOLOGY'
            )
        ),

    CONSTRAINT uq_semantic_embeddings_entity
        UNIQUE (entity_type, entity_id)
);

-- Supports cosine-distance similarity searches.
CREATE INDEX idx_semantic_embeddings_cosine
    ON semantic_embeddings
    USING hnsw (embedding vector_cosine_ops);

-- Supports filtering embeddings by entity type.
CREATE INDEX idx_semantic_embeddings_entity_type
    ON semantic_embeddings (entity_type);
