-- CREATE TABLE IF NOT EXISTS wallets (
--     id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--     user_id         UUID            NOT NULL,
--     currency        VARCHAR(8)      NOT NULL DEFAULT 'VND',
--     balance         NUMERIC(20,2)   NOT NULL DEFAULT 0,
--     status          VARCHAR(32)     NOT NULL DEFAULT 'ACTIVE',
--     version         BIGINT          NOT NULL DEFAULT 0,   -- optimistic locking
--     created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
--     updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
--     CONSTRAINT chk_balance_non_negative CHECK (balance >= 0)
-- );
--
-- CREATE INDEX IF NOT EXISTS idx_wallets_user_id ON wallets(user_id);

-- wallets
CREATE TABLE IF NOT EXISTS wallets (
     id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
     user_id                UUID NOT NULL,                 -- reference to User Service
     wallet_type            VARCHAR(20) NOT NULL DEFAULT 'MAIN', -- MAIN, SAVINGS, BUSINESS
     status                 VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, FROZEN, CLOSED
     available_balance      NUMERIC(20,4) NOT NULL DEFAULT 0 CHECK (available_balance >= 0),
     currency               VARCHAR(3) NOT NULL,           -- ISO 4217 (USD, VND, ...)
     version                BIGINT          NOT NULL DEFAULT 0,   -- optimistic locking
     created_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
     updated_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
     UNIQUE(user_id, wallet_type, currency)
);
CREATE INDEX IF NOT EXISTS idx_wallets_user_id ON wallets(user_id);

-- balances (separate for better concurrency control)
-- CREATE TABLE IF NOT EXISTS balances (
--       wallet_id       UUID PRIMARY KEY REFERENCES wallets(id),
--       available       NUMERIC(20,4) NOT NULL DEFAULT 0 CHECK (available >= 0),
--       held            NUMERIC(20,4) NOT NULL DEFAULT 0 CHECK (held >= 0),  -- reserved for pending transfers
--       version         BIGINT NOT NULL DEFAULT 0,     -- optimistic locking
--       updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
-- );

-- balance_reservations (for Saga)
CREATE TABLE IF NOT EXISTS balance_reservations (
      id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      wallet_id       UUID NOT NULL REFERENCES wallets(id),
      transaction_id  UUID NOT NULL,                 -- reference to Transaction Service
      amount          NUMERIC(20,4) NOT NULL,
      status          VARCHAR(20) NOT NULL,          -- RESERVED, COMMITTED, RELEASED
      expires_at      TIMESTAMPTZ,
      created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Optional: balance history for quick audit inside Wallet Service
CREATE TABLE IF NOT EXISTS balance_ledger (
    id              BIGSERIAL PRIMARY KEY,
    wallet_id       UUID NOT NULL,
    change_amount   NUMERIC(20,4) NOT NULL,
    balance_after   NUMERIC(20,4) NOT NULL,
    reason          VARCHAR(50),                   -- TRANSFER_OUT, TRANSFER_IN, TOPUP, ...
    reference_id    UUID,                          -- transaction_id or payment_id
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Transactional outbox table (Debezium outbox event router convention).
-- A row is inserted here in the SAME local transaction as the business
-- table update. Debezium CDC tails the WAL, picks up the insert, and
-- routes it to a Kafka topic named "<route.by.field>.events".
CREATE TABLE IF NOT EXISTS outbox_event (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregate_type   VARCHAR(255) NOT NULL,   -- e.g. "wallet"
    aggregate_id     VARCHAR(255) NOT NULL,   -- transactionId (saga correlation id)
    type            VARCHAR(255) NOT NULL,   -- e.g. "SourceDebited"
    payload         JSONB        NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Idempotency ledger to guard against duplicate Kafka delivery / consumer
-- reprocessing in addition to the Redis fast-path cache.
CREATE TABLE IF NOT EXISTS processed_event (
    event_id        UUID PRIMARY KEY,
    processed_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
