-- V4__create_processed_events_table.sql
-- Table for enforcing Kafka consumer idempotency (deduplication of incoming events)

CREATE TABLE IF NOT EXISTS processed_events (
    event_id     VARCHAR(100)             NOT NULL,
    event_type   VARCHAR(100)             NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_processed_events PRIMARY KEY (event_id)
);

CREATE INDEX IF NOT EXISTS idx_processed_events_type ON processed_events(event_type);
