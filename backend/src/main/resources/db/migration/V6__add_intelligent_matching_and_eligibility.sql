-- Phase D: Eligibility Engine and Intelligent Matching
-- Additive migration. Existing Phase B and Phase C structures remain unchanged.

-- 1. Startup project experience
CREATE TABLE startup_experiences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    startup_id UUID NOT NULL REFERENCES startups(id) ON DELETE CASCADE,
    project_name VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    domain VARCHAR(150),
    client_name VARCHAR(200),
    completion_year SMALLINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_startup_experience_year
        CHECK (completion_year IS NULL OR
               completion_year BETWEEN 1900 AND 2100)
);

CREATE INDEX idx_startup_experiences_startup
    ON startup_experiences(startup_id);


-- 2. Startup proposed project budget range
ALTER TABLE startups
    ADD COLUMN project_budget_min NUMERIC(15, 2),
    ADD COLUMN project_budget_max NUMERIC(15, 2);

ALTER TABLE startups
    ADD CONSTRAINT chk_startup_project_budget_range
    CHECK (
        (project_budget_min IS NULL OR project_budget_min >= 0)
        AND
        (project_budget_max IS NULL OR project_budget_max >= 0)
        AND
        (
            project_budget_min IS NULL
            OR project_budget_max IS NULL
            OR project_budget_min <= project_budget_max
        )
    );


-- 3. Documents required for individual government problems
CREATE TABLE problem_required_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    problem_id UUID NOT NULL
        REFERENCES government_problems(id) ON DELETE CASCADE,
    document_type VARCHAR(100) NOT NULL,
    description TEXT,
    mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_problem_required_document
        UNIQUE (problem_id, document_type)
);

CREATE INDEX idx_problem_required_documents_problem
    ON problem_required_documents(problem_id);


-- 4. Configurable Phase D matching weights
CREATE TABLE matching_weight_configurations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    configuration_name VARCHAR(100) NOT NULL,
    semantic_weight NUMERIC(5, 4) NOT NULL DEFAULT 0.3500,
    technology_weight NUMERIC(5, 4) NOT NULL DEFAULT 0.2500,
    domain_weight NUMERIC(5, 4) NOT NULL DEFAULT 0.1500,
    experience_weight NUMERIC(5, 4) NOT NULL DEFAULT 0.1000,
    budget_weight NUMERIC(5, 4) NOT NULL DEFAULT 0.1000,
    other_weight NUMERIC(5, 4) NOT NULL DEFAULT 0.0500,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_matching_weights_range CHECK (
        semantic_weight BETWEEN 0 AND 1
        AND technology_weight BETWEEN 0 AND 1
        AND domain_weight BETWEEN 0 AND 1
        AND experience_weight BETWEEN 0 AND 1
        AND budget_weight BETWEEN 0 AND 1
        AND other_weight BETWEEN 0 AND 1
    ),

    CONSTRAINT chk_matching_weights_total CHECK (
        semantic_weight + technology_weight + domain_weight
        + experience_weight + budget_weight + other_weight = 1.0000
    )
);

CREATE UNIQUE INDEX uq_matching_weight_active
    ON matching_weight_configurations(active)
    WHERE active = TRUE;

INSERT INTO matching_weight_configurations (
    configuration_name,
    semantic_weight,
    technology_weight,
    domain_weight,
    experience_weight,
    budget_weight,
    other_weight,
    active
)
VALUES (
    'PHASE_D_DEFAULT',
    0.3500,
    0.2500,
    0.1500,
    0.1000,
    0.1000,
    0.0500,
    TRUE
);


-- 5. Persist eligibility decisions and Phase D matching results
CREATE TABLE startup_matching_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    problem_id UUID NOT NULL
        REFERENCES government_problems(id) ON DELETE CASCADE,

    startup_id UUID NOT NULL
        REFERENCES startups(id) ON DELETE CASCADE,

    weight_configuration_id UUID
        REFERENCES matching_weight_configurations(id),

    eligibility_status VARCHAR(20) NOT NULL,

    eligibility_reasons JSONB NOT NULL DEFAULT '[]'::JSONB,
    matching_explanations JSONB NOT NULL DEFAULT '[]'::JSONB,

    semantic_score NUMERIC(5, 2),
    technology_score NUMERIC(5, 2),
    domain_score NUMERIC(5, 2),
    experience_score NUMERIC(5, 2),
    budget_score NUMERIC(5, 2),
    other_score NUMERIC(5, 2),

    overall_score NUMERIC(5, 2),
    ranking_position INTEGER,

    evaluated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_startup_matching_problem
        UNIQUE (problem_id, startup_id),

    CONSTRAINT chk_startup_matching_eligibility
        CHECK (eligibility_status IN ('ELIGIBLE', 'INELIGIBLE')),

    CONSTRAINT chk_startup_matching_scores CHECK (
        (semantic_score IS NULL OR semantic_score BETWEEN 0 AND 100)
        AND (technology_score IS NULL OR technology_score BETWEEN 0 AND 100)
        AND (domain_score IS NULL OR domain_score BETWEEN 0 AND 100)
        AND (experience_score IS NULL OR experience_score BETWEEN 0 AND 100)
        AND (budget_score IS NULL OR budget_score BETWEEN 0 AND 100)
        AND (other_score IS NULL OR other_score BETWEEN 0 AND 100)
        AND (overall_score IS NULL OR overall_score BETWEEN 0 AND 100)
    ),

    CONSTRAINT chk_startup_matching_rank
        CHECK (ranking_position IS NULL OR ranking_position > 0),

    CONSTRAINT chk_startup_matching_eligibility_rank
        CHECK (
            eligibility_status = 'ELIGIBLE'
            OR ranking_position IS NULL
        )
);

CREATE INDEX idx_startup_matching_problem_rank
    ON startup_matching_results(problem_id, ranking_position);

CREATE INDEX idx_startup_matching_startup
    ON startup_matching_results(startup_id);

CREATE INDEX idx_startup_matching_eligibility
    ON startup_matching_results(problem_id, eligibility_status);
-- 6. Eligible results must contain complete scores and a ranking
ALTER TABLE startup_matching_results
ADD CONSTRAINT chk_eligible_matching_scores
CHECK (
    eligibility_status <> 'ELIGIBLE'
    OR (
        semantic_score IS NOT NULL
        AND technology_score IS NOT NULL
        AND domain_score IS NOT NULL
        AND experience_score IS NOT NULL
        AND budget_score IS NOT NULL
        AND other_score IS NOT NULL
        AND overall_score IS NOT NULL
        AND ranking_position IS NOT NULL
    )
);