CREATE TABLE pilot_milestones (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pilot_project_id UUID NOT NULL REFERENCES pilot_projects(id) ON DELETE CASCADE,
    created_by_user_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    deliverables TEXT,
    planned_start_date DATE NOT NULL,
    due_date DATE NOT NULL,
    actual_start_date DATE,
    completed_at TIMESTAMPTZ,
    completion_percentage INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(25) NOT NULL DEFAULT 'NOT_STARTED',
    milestone_order INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_milestone_completion
        CHECK (completion_percentage BETWEEN 0 AND 100),

    CONSTRAINT chk_milestone_dates
        CHECK (due_date >= planned_start_date),

    CONSTRAINT chk_milestone_order
        CHECK (milestone_order > 0),

    CONSTRAINT chk_milestone_status
        CHECK (status IN (
            'NOT_STARTED',
            'IN_PROGRESS',
            'SUBMITTED',
            'APPROVED',
            'REVISION_REQUIRED',
            'DELAYED'
        ))
);

CREATE TABLE pilot_milestone_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    milestone_id UUID NOT NULL REFERENCES pilot_milestones(id) ON DELETE CASCADE,
    changed_by_user_id UUID NOT NULL REFERENCES users(id),
    previous_status VARCHAR(25),
    new_status VARCHAR(25) NOT NULL,
    previous_completion_percentage INTEGER,
    new_completion_percentage INTEGER NOT NULL,
    comments TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_milestone_history_new_completion
        CHECK (new_completion_percentage BETWEEN 0 AND 100),

    CONSTRAINT chk_milestone_history_previous_completion
        CHECK (
            previous_completion_percentage IS NULL
            OR previous_completion_percentage BETWEEN 0 AND 100
        )
);

CREATE INDEX idx_pilot_milestones_project
    ON pilot_milestones(pilot_project_id, milestone_order, due_date);

CREATE INDEX idx_pilot_milestones_status
    ON pilot_milestones(status);

CREATE INDEX idx_pilot_milestones_due_date
    ON pilot_milestones(due_date);

CREATE INDEX idx_pilot_milestone_history
    ON pilot_milestone_status_history(milestone_id, created_at DESC);