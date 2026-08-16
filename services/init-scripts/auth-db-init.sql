-- credentials
CREATE TABLE credentials (
     user_id         UUID PRIMARY KEY,              -- reference to User Service
     password_hash   VARCHAR(255) NOT NULL,
     password_updated_at TIMESTAMPTZ,
     failed_attempts INT DEFAULT 0,
     locked_until    TIMESTAMPTZ,
     created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
     updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- refresh_tokens
CREATE TABLE refresh_tokens (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL,
    token_hash      VARCHAR(255) NOT NULL UNIQUE,
    device_id       VARCHAR(255),
    expires_at      TIMESTAMPTZ NOT NULL,
    revoked         BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- mfa_secrets
CREATE TABLE mfa_secrets (
     user_id         UUID PRIMARY KEY,
     secret          VARCHAR(255) NOT NULL,         -- TOTP secret (encrypted)
     is_enabled      BOOLEAN DEFAULT FALSE,
     backup_codes    TEXT[],                        -- hashed backup codes
     created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
-- login_history
CREATE TABLE login_history (
   id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
   user_id         UUID NOT NULL,
   ip_address      INET,
   user_agent      TEXT,
   device_id       VARCHAR(255),
   status          VARCHAR(20),                   -- SUCCESS, FAILED, BLOCKED
   created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);