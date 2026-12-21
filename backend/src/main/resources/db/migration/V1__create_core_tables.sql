
-- Enable UUID generation
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. Roles
CREATE TABLE roles (
    id SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO roles (name)
VALUES ('GOVERNMENT'), ('STARTUP'), ('ADMIN');

-- 2. Users
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_users_email_lower CHECK (email = lower(email))
);

-- 3. User Roles
CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id SMALLINT NOT NULL REFERENCES roles(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, role_id)
);

-- 4. Government Departments
CREATE TABLE government_departments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(200) NOT NULL,
    ministry VARCHAR(200),
    level VARCHAR(10) NOT NULL,
    state VARCHAR(60),
    contact_email VARCHAR(254) NOT NULL,
    contact_phone VARCHAR(20),
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_departments_user UNIQUE (user_id),
    CONSTRAINT uq_departments_name_state UNIQUE NULLS NOT DISTINCT (name, state),
    CONSTRAINT chk_departments_level CHECK (level IN ('CENTRAL', 'STATE', 'LOCAL'))
);

-- 5. Government Problems
CREATE TABLE government_problems (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    department_id UUID NOT NULL REFERENCES government_departments(id),
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    domain VARCHAR(100) NOT NULL,
    budget_min NUMERIC(14,2),
    budget_max NUMERIC(14,2),
    deadline DATE,
    status VARCHAR(10) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_problems_status CHECK (status IN ('DRAFT', 'OPEN', 'CLOSED')),
    CONSTRAINT chk_problems_budget CHECK (
        (budget_min IS NULL OR budget_min >= 0)
        AND (budget_max IS NULL OR budget_max >= 0)
        AND (budget_min IS NULL OR budget_max IS NULL OR budget_max >= budget_min)
    )
);

-- 6. Problem Requirements
CREATE TABLE problem_requirements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    problem_id UUID NOT NULL REFERENCES government_problems(id) ON DELETE CASCADE,
    requirement_type VARCHAR(20) NOT NULL,
    description TEXT NOT NULL,
    mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_requirements_type CHECK (
        requirement_type IN ('TECHNICAL', 'ELIGIBILITY', 'OTHER')
    )
);

-- 7. Startups
CREATE TABLE startups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(200) NOT NULL,
    registration_number VARCHAR(50) NOT NULL UNIQUE,
    dpiit_number VARCHAR(30) UNIQUE,
    sector VARCHAR(100) NOT NULL,
    founded_year SMALLINT,
    team_size INTEGER,
    city VARCHAR(80),
    state VARCHAR(60),
    website VARCHAR(255),
    description TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_startups_user UNIQUE (user_id),
    CONSTRAINT chk_startups_year CHECK (
        founded_year IS NULL OR founded_year BETWEEN 1900 AND 2100
    ),
    CONSTRAINT chk_startups_team CHECK (team_size IS NULL OR team_size >= 1)
);

-- 8. Startup Documents
CREATE TABLE startup_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    startup_id UUID NOT NULL REFERENCES startups(id) ON DELETE CASCADE,
    document_type VARCHAR(40) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 9. Startup Products
CREATE TABLE startup_products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    startup_id UUID NOT NULL REFERENCES startups(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    stage VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_products_startup_name UNIQUE (startup_id, name),
    CONSTRAINT chk_products_stage CHECK (stage IN ('IDEA', 'PROTOTYPE', 'MARKET'))
);

-- 10. Startup Technologies
CREATE TABLE startup_technologies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    startup_id UUID NOT NULL REFERENCES startups(id) ON DELETE CASCADE,
    technology_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_technologies_startup_name UNIQUE (startup_id, technology_name)
);

-- Indexes
CREATE INDEX idx_problems_department ON government_problems(department_id);
CREATE INDEX idx_problems_status ON government_problems(status);
CREATE INDEX idx_requirements_problem ON problem_requirements(problem_id);
CREATE INDEX idx_documents_startup ON startup_documents(startup_id);
CREATE INDEX idx_technologies_startup ON startup_technologies(startup_id);
