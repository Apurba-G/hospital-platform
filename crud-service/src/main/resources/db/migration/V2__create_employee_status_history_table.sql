-- V2__create_employee_status_history_table.sql
-- Audit table for tracking employee status state machine transitions

CREATE TABLE IF NOT EXISTS employee_status_history (
    id          UUID                     NOT NULL,
    employee_id UUID                     NOT NULL,
    from_status VARCHAR(30)              NOT NULL CHECK (from_status IN ('PENDING_ACCOUNT', 'ACTIVE', 'INACTIVE', 'ON_LEAVE', 'ONBOARDING_FAILED', 'TERMINATED')),
    to_status   VARCHAR(30)              NOT NULL CHECK (to_status IN ('PENDING_ACCOUNT', 'ACTIVE', 'INACTIVE', 'ON_LEAVE', 'ONBOARDING_FAILED', 'TERMINATED')),
    reason      VARCHAR(255),
    changed_by  UUID                     NOT NULL,
    changed_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_employee_status_history PRIMARY KEY (id),
    CONSTRAINT fk_status_history_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_status_history_emp_id ON employee_status_history(employee_id);
