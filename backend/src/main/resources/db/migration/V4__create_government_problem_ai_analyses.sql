CREATE TABLE government_problem_ai_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    problem_id UUID NOT NULL UNIQUE,

    domain VARCHAR(100) NOT NULL,

    keywords JSONB NOT NULL,

    required_technologies JSONB NOT NULL,

    expected_outcomes JSONB NOT NULL,

    technical_requirements JSONB NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ai_analysis_government_problem
        FOREIGN KEY (problem_id)
        REFERENCES government_problems(id)
        ON DELETE CASCADE
);