-- V3: Private document storage and document-level verification

-- 1. Extend existing startup documents.
-- Existing file_url values are retained for legacy records.
ALTER TABLE startup_documents
    ALTER COLUMN file_url DROP NOT NULL,
    ADD COLUMN storage_key VARCHAR(255),
    ADD COLUMN content_type VARCHAR(100),
    ADD COLUMN file_size BIGINT,
    ADD COLUMN verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN verification_remarks TEXT,
    ADD COLUMN verified_at TIMESTAMPTZ,
    ADD COLUMN verified_by UUID REFERENCES users(id);

ALTER TABLE startup_documents
    ADD CONSTRAINT uq_startup_document_type
        UNIQUE (startup_id, document_type),
    ADD CONSTRAINT chk_startup_document_verification_status
        CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')),
    ADD CONSTRAINT chk_startup_document_file_size
        CHECK (file_size IS NULL OR file_size BETWEEN 1 AND 5242880);

CREATE INDEX idx_startup_documents_verification
    ON startup_documents(verification_status);

-- 2. Create government documents.
CREATE TABLE government_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id UUID NOT NULL
        REFERENCES government_departments(id) ON DELETE CASCADE,
    document_type VARCHAR(40) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    storage_key VARCHAR(255),
    content_type VARCHAR(100),
    file_size BIGINT,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verification_remarks TEXT,
    verified_at TIMESTAMPTZ,
    verified_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT uq_government_document_type
        UNIQUE (department_id, document_type),

    CONSTRAINT chk_government_document_verification_status
        CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')),

    CONSTRAINT chk_government_document_file_size
        CHECK (file_size IS NULL OR file_size BETWEEN 1 AND 5242880)
);

CREATE INDEX idx_government_documents_verification
    ON government_documents(verification_status);

CREATE INDEX idx_government_documents_department
    ON government_documents(department_id);
