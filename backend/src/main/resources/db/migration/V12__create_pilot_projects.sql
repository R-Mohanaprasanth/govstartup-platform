CREATE TABLE pilot_projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    proposal_id UUID NOT NULL UNIQUE REFERENCES proposals(id),
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    project_objectives TEXT NOT NULL,
    approved_budget NUMERIC(15, 2) NOT NULL,
    start_date DATE NOT NULL,
    expected_end_date DATE NOT NULL,
    actual_end_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_pilot_budget CHECK (approved_budget >= 0),
    CONSTRAINT chk_pilot_dates CHECK (expected_end_date >= start_date),
    CONSTRAINT chk_pilot_status CHECK (
        status IN (
            'NOT_STARTED',
            'PLANNING',
            'IN_PROGRESS',
            'ON_HOLD',
            'COMPLETED',
            'CANCELLED'
        )
    )
);

CREATE INDEX idx_pilot_projects_status ON pilot_projects(status);
CREATE INDEX idx_pilot_projects_created_at ON pilot_projects(created_at DESC);

CREATE TABLE pilot_project_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pilot_project_id UUID NOT NULL
        REFERENCES pilot_projects(id) ON DELETE CASCADE,
    changed_by_user_id UUID NOT NULL REFERENCES users(id),
    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    comments TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_pilot_history_status CHECK (
        new_status IN (
            'NOT_STARTED',
            'PLANNING',
            'IN_PROGRESS',
            'ON_HOLD',
            'COMPLETED',
            'CANCELLED'
        )
    )
);

CREATE INDEX idx_pilot_history_project
    ON pilot_project_status_history(pilot_project_id, created_at DESC);