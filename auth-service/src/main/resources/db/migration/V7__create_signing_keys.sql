CREATE TABLE IF NOT EXISTS signing_keys (
                                            kid             VARCHAR(64) PRIMARY KEY,
    public_key_pem  TEXT NOT NULL,
    private_key_pem TEXT NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    retired_at      TIMESTAMPTZ
    );
CREATE INDEX IF NOT EXISTS idx_signing_keys_status ON signing_keys (status);