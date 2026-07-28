CREATE TABLE IF NOT EXISTS permissions (
                                           id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(50) NOT NULL UNIQUE,
    permission_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD'
    );