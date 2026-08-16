-- CREATE TABLE IF NOT EXISTS users (
--     id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--     full_name       VARCHAR(255)        NOT NULL,
--     email           VARCHAR(255) UNIQUE NOT NULL,
--     phone_number    VARCHAR(32),
--     status          VARCHAR(32)         NOT NULL DEFAULT 'ACTIVE',
--     created_at      TIMESTAMPTZ         NOT NULL DEFAULT now(),
--     updated_at      TIMESTAMPTZ         NOT NULL DEFAULT now()
-- );

-- users
CREATE TABLE IF NOT EXISTS users (
       id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       phone_number    VARCHAR(20) UNIQUE,
       email           VARCHAR(255) UNIQUE,
       username        VARCHAR(50) UNIQUE,
       full_name       VARCHAR(150),
       date_of_birth   DATE,
       status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, INACTIVE, BLOCKED, DELETED
       kyc_status      VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, VERIFIED, REJECTED
       created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
       updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- user_profiles (optional extra info)
CREATE TABLE IF NOT EXISTS user_profiles (
       user_id         UUID PRIMARY KEY REFERENCES users(id),
       avatar_url      TEXT,
       gender          VARCHAR(10),
       nationality     VARCHAR(50),
       created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
       updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- kyc_documents
CREATE TABLE IF NOT EXISTS kyc_documents (
       id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       user_id         UUID NOT NULL,
       document_type   VARCHAR(30) NOT NULL,          -- ID_CARD, PASSPORT, SELFIE, etc.
       document_number VARCHAR(100),
       file_url        TEXT NOT NULL,
       status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
       verified_at     TIMESTAMPTZ,
       created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- user_devices
CREATE TABLE IF NOT EXISTS user_devices (
      id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      user_id         UUID NOT NULL,
      device_id       VARCHAR(255) NOT NULL,
      device_type     VARCHAR(30),                   -- ANDROID, IOS, WEB
      device_name     VARCHAR(100),
      push_token      TEXT,
      last_active_at  TIMESTAMPTZ,
      is_trusted      BOOLEAN DEFAULT FALSE,
      created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      UNIQUE(user_id, device_id)
);

-- addresses
CREATE TABLE IF NOT EXISTS addresses (
       id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
       user_id         UUID NOT NULL,
       type            VARCHAR(20),                   -- HOME, WORK, BILLING
       address_line1   VARCHAR(255),
       address_line2   VARCHAR(255),
       city            VARCHAR(100),
       state           VARCHAR(100),
       country         VARCHAR(50),
       postal_code     VARCHAR(20),
       is_primary      BOOLEAN DEFAULT FALSE,
       created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);