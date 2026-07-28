-- V1__create_employee.sql
-- Create employees table for hospital staff record management

CREATE TABLE IF NOT EXISTS employees (
    id            UUID                     NOT NULL,
    employee_code VARCHAR(50)              NOT NULL UNIQUE,
    first_name    VARCHAR(100)             NOT NULL,
    last_name     VARCHAR(100)             NOT NULL,
    email         VARCHAR(150)             NOT NULL UNIQUE,
    department    VARCHAR(100),
    designation   VARCHAR(100),
    status        VARCHAR(30)              NOT NULL CHECK (status IN ('PENDING_ACCOUNT', 'ACTIVE', 'INACTIVE', 'ON_LEAVE', 'ONBOARDING_FAILED', 'TERMINATED')),
    auth_user_id  UUID                     UNIQUE,
    created_by    UUID                     NOT NULL,
    updated_by    UUID                     NOT NULL,
    version       INTEGER                  NOT NULL DEFAULT 0,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_employees PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_employees_email ON employees(email);
CREATE INDEX IF NOT EXISTS idx_employees_status ON employees(status);
CREATE INDEX IF NOT EXISTS idx_employees_dept ON employees(department);
