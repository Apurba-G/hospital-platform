-- V5__seed_system_actor.sql
-- Seed initial system audit indices and comments

COMMENT ON TABLE employees IS 'Core hospital staff directory and status tracking';
COMMENT ON TABLE employee_status_history IS 'Audit log of state machine status changes';
COMMENT ON TABLE employee_documents IS 'Uploaded compliance and identification documents';
COMMENT ON TABLE processed_events IS 'Idempotency record for consumed Kafka events';
