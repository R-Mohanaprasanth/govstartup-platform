-- Add verification workflow to government departments
ALTER TABLE government_departments
ADD COLUMN verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
ADD COLUMN verification_remarks TEXT,
ADD COLUMN verified_at TIMESTAMPTZ,
ADD COLUMN verified_by UUID REFERENCES users(id);

-- Add verification workflow to startups
ALTER TABLE startups
ADD COLUMN verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
ADD COLUMN verification_remarks TEXT,
ADD COLUMN verified_at TIMESTAMPTZ,
ADD COLUMN verified_by UUID REFERENCES users(id);

-- Restrict verification status values
ALTER TABLE government_departments
ADD CONSTRAINT chk_department_verification_status
CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED'));

ALTER TABLE startups
ADD CONSTRAINT chk_startup_verification_status
CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED'));

-- Index verification queues
CREATE INDEX idx_departments_verification_status
ON government_departments(verification_status);

CREATE INDEX idx_startups_verification_status
ON startups(verification_status);
