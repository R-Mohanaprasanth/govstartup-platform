CREATE TABLE pilot_kpis (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pilot_project_id UUID NOT NULL
        REFERENCES pilot_projects(id) ON DELETE CASCADE,
    created_by_user_id UUID NOT NULL REFERENCES users(id),

    name VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    unit VARCHAR(50) NOT NULL,

    baseline_value NUMERIC(15, 4) NOT NULL,
    target_value NUMERIC(15, 4) NOT NULL,

    direction VARCHAR(20) NOT NULL,
    measurement_frequency VARCHAR(20) NOT NULL,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_kpi_direction CHECK (
        direction IN ('HIGHER_IS_BETTER', 'LOWER_IS_BETTER')
    ),

    CONSTRAINT chk_kpi_frequency CHECK (
        measurement_frequency IN (
            'WEEKLY', 'MONTHLY', 'QUARTERLY', 'ONE_TIME'
        )
    ),

    CONSTRAINT chk_kpi_target_direction CHECK (
        (direction = 'HIGHER_IS_BETTER' AND target_value > baseline_value)
        OR
        (direction = 'LOWER_IS_BETTER' AND target_value < baseline_value)
    )
);

CREATE UNIQUE INDEX uq_pilot_kpi_name
    ON pilot_kpis(pilot_project_id, LOWER(name));

CREATE INDEX idx_pilot_kpis_project
    ON pilot_kpis(pilot_project_id, active);


CREATE TABLE pilot_kpi_measurements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    kpi_id UUID NOT NULL
        REFERENCES pilot_kpis(id) ON DELETE CASCADE,

    submitted_by_user_id UUID NOT NULL REFERENCES users(id),
    reviewed_by_user_id UUID REFERENCES users(id),

    measured_value NUMERIC(15, 4) NOT NULL,
    measurement_date DATE NOT NULL,
    comments TEXT,

    status VARCHAR(25) NOT NULL DEFAULT 'SUBMITTED',
    review_comments TEXT,
    reviewed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_kpi_measurement_status CHECK (
        status IN ('SUBMITTED', 'VERIFIED', 'REVISION_REQUIRED')
    )
);

CREATE INDEX idx_kpi_measurements_kpi_date
    ON pilot_kpi_measurements(kpi_id, measurement_date DESC);

CREATE INDEX idx_kpi_measurements_status
    ON pilot_kpi_measurements(status);


CREATE TABLE pilot_kpi_measurement_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    measurement_id UUID NOT NULL
        REFERENCES pilot_kpi_measurements(id) ON DELETE CASCADE,

    changed_by_user_id UUID NOT NULL REFERENCES users(id),

    previous_value NUMERIC(15, 4),
    new_value NUMERIC(15, 4) NOT NULL,

    previous_status VARCHAR(25),
    new_status VARCHAR(25) NOT NULL,

    comments TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_kpi_history_status CHECK (
        new_status IN ('SUBMITTED', 'VERIFIED', 'REVISION_REQUIRED')
    )
);

CREATE INDEX idx_kpi_measurement_history
    ON pilot_kpi_measurement_history(measurement_id, created_at DESC);