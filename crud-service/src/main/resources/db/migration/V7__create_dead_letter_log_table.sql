-- V7__create_dead_letter_log_table.sql
-- Create table for storing failed Kafka events (Dead Letter Queue audit log)

CREATE TABLE IF NOT EXISTS dead_letter_log (
    id            UUID                     NOT NULL,
    event_id      VARCHAR(100)             NOT NULL,
    event_type    VARCHAR(100)             NOT NULL,
    payload       TEXT                     NOT NULL,
    error_message TEXT,
    received_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_dead_letter_log PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_dead_letter_log_event_id ON dead_letter_log(event_id);
