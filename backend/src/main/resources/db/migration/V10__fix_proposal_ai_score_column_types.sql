ALTER TABLE proposal_ai_analyses
    ALTER COLUMN problem_alignment_score TYPE INTEGER,
    ALTER COLUMN technical_feasibility_score TYPE INTEGER,
    ALTER COLUMN budget_assessment_score TYPE INTEGER,
    ALTER COLUMN timeline_assessment_score TYPE INTEGER,
    ALTER COLUMN overall_score TYPE INTEGER;