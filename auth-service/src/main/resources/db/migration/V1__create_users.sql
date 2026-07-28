CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
                       id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       username               VARCHAR(100) NOT NULL UNIQUE,
                       email                  VARCHAR(150) NOT NULL UNIQUE,
                       password_hash          VARCHAR(255) NOT NULL,
                       account_status         VARCHAR(30)  NOT NULL DEFAULT 'PENDING_ACTIVATION',
                       failed_login_attempts  INT          NOT NULL DEFAULT 0,
                       locked_until           TIMESTAMPTZ  NULL,
                       version                INT          NOT NULL DEFAULT 0,
                       created_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
                       updated_at             TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_users_account_status ON users (account_status);