CREATE TABLE document_ai_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    government_document_id UUID
        REFERENCES government_documents(id) ON DELETE CASCADE,

    startup_document_id UUID
        REFERENCES startup_documents(id) ON DELETE CASCADE,

    document_owner_type VARCHAR(20) NOT NULL,
    document_type VARCHAR(40) NOT NULL,
    source_file_name VARCHAR(255) NOT NULL,

    page_count INTEGER NOT NULL,

    classification_result JSONB NOT NULL,
    completeness_result JSONB NOT NULL,
    inconsistency_result JSONB NOT NULL,

    model_name VARCHAR(100) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_document_ai_owner_type
        CHECK (document_owner_type IN ('GOVERNMENT', 'STARTUP')),

    CONSTRAINT chk_document_ai_document_link
        CHECK (
            (government_document_id IS NOT NULL AND startup_document_id IS NULL)
            OR
            (government_document_id IS NULL AND startup_document_id IS NOT NULL)
        )
);

CREATE INDEX idx_document_ai_government_history
    ON document_ai_analyses (government_document_id, created_at DESC);

CREATE INDEX idx_document_ai_startup_history
    ON document_ai_analyses (startup_document_id, created_at DESC);