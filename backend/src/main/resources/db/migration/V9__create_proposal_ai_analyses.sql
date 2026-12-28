CREATE TABLE proposal_ai_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    proposal_id UUID NOT NULL REFERENCES proposals(id) ON DELETE CASCADE,
    summary TEXT NOT NULL,
    problem_alignment_score SMALLINT NOT NULL CHECK (problem_alignment_score BETWEEN 0 AND 100),
    technical_feasibility_score SMALLINT NOT NULL CHECK (technical_feasibility_score BETWEEN 0 AND 100),
    budget_assessment_score SMALLINT NOT NULL CHECK (budget_assessment_score BETWEEN 0 AND 100),
    timeline_assessment_score SMALLINT NOT NULL CHECK (timeline_assessment_score BETWEEN 0 AND 100),
    overall_score SMALLINT NOT NULL CHECK (overall_score BETWEEN 0 AND 100),
    strengths JSONB NOT NULL,
    weaknesses JSONB NOT NULL,
    implementation_risks JSONB NOT NULL,
    missing_information JSONB NOT NULL,
    recommendations JSONB NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_proposal_ai_analyses_proposal_created
    ON proposal_ai_analyses(proposal_id, created_at DESC);
