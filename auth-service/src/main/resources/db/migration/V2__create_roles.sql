CREATE TABLE IF NOT EXISTS roles (
                                     id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name      VARCHAR(50) NOT NULL UNIQUE,
    role_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD'
    );