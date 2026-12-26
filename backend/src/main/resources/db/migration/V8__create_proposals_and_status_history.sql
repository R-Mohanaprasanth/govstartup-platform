CREATE TABLE proposals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invitation_id UUID NOT NULL UNIQUE
        REFERENCES startup_invitations(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    executive_summary TEXT NOT NULL,
    proposed_solution TEXT NOT NULL,
    technical_approach TEXT,
    implementation_plan TEXT,
    expected_outcomes TEXT,
    requested_budget NUMERIC(15, 2),
    estimated_timeline_weeks INTEGER,
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_proposal_status CHECK (
        status IN (
            'SUBMITTED',
            'UNDER_REVIEW',
            'REVISION_REQUESTED',
            'ACCEPTED',
            'REJECTED'
        )
    ),
    CONSTRAINT chk_proposal_budget CHECK (
        requested_budget IS NULL OR requested_budget >= 0
    ),
    CONSTRAINT chk_proposal_timeline CHECK (
        estimated_timeline_weeks IS NULL OR estimated_timeline_weeks > 0
    )
);

CREATE INDEX idx_proposals_status ON proposals(status);
CREATE INDEX idx_proposals_submitted_at ON proposals(submitted_at DESC);

CREATE TABLE proposal_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    proposal_id UUID NOT NULL
        REFERENCES proposals(id) ON DELETE CASCADE,
    changed_by_user_id UUID NOT NULL
        REFERENCES users(id),
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    comments TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_proposal_history_new_status CHECK (
        new_status IN (
            'SUBMITTED',
            'UNDER_REVIEW',
            'REVISION_REQUESTED',
            'ACCEPTED',
            'REJECTED'
        )
    )
);

CREATE INDEX idx_proposal_history_proposal
    ON proposal_status_history(proposal_id, created_at DESC);