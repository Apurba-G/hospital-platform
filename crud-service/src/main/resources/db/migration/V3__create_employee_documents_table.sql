-- V3__create_employee_documents_table.sql
-- Table for tracking compliance, verification, and uploaded employee documents

CREATE TABLE IF NOT EXISTS employee_documents (
    id            UUID                     NOT NULL,
    employee_id   UUID                     NOT NULL,
    document_type VARCHAR(80)              NOT NULL,
    file_ref      VARCHAR(512)             NOT NULL,
    expiry_date   DATE,
    verified      BOOLEAN                  NOT NULL DEFAULT FALSE,
    uploaded_by   UUID                     NOT NULL,
    uploaded_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_employee_documents PRIMARY KEY (id),
    CONSTRAINT fk_employee_documents_emp FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT uq_edoc_employee_document_type UNIQUE (employee_id, document_type)
);

CREATE INDEX IF NOT EXISTS idx_employee_docs_emp_id ON employee_documents(employee_id);
