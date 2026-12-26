-- Phase E: Government to Startup Invitations

CREATE TABLE startup_invitations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    matching_result_id UUID NOT NULL
        REFERENCES startup_matching_results(id) ON DELETE CASCADE,

    message TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    invited_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_startup_invitation_matching_result
        UNIQUE (matching_result_id),

    CONSTRAINT chk_startup_invitation_status
        CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED', 'EXPIRED'))
);

CREATE INDEX idx_startup_invitations_matching_result
    ON startup_invitations(matching_result_id);

CREATE INDEX idx_startup_invitations_status
    ON startup_invitations(status);
