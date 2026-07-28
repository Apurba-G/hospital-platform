-- V6__add_employee_search_indexes.sql
-- Optimization indices for filtering employees by department and status combinations

CREATE INDEX IF NOT EXISTS idx_emp_dept_status ON employees(department, status);
CREATE INDEX IF NOT EXISTS idx_emp_auth_user_id ON employees(auth_user_id);
