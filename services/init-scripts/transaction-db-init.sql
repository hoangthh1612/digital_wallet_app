-- CREATE TABLE IF NOT EXISTS transactions (
--     id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
--     from_wallet_id      UUID            NOT NULL,
--     to_wallet_id        UUID            NOT NULL,
--     amount              NUMERIC(20,2)   NOT NULL,
--     currency            VARCHAR(8)      NOT NULL DEFAULT 'VND',
--     status              VARCHAR(32)     NOT NULL DEFAULT 'STARTED',
--     -- STARTED -> SOURCE_DEBITED -> COMPLETED
--     --                          \-> COMPENSATING -> COMPENSATED (= FAILED)
--     -- STARTED -> FAILED (source debit rejected up front)
--     failure_reason      VARCHAR(512),
--     created_at          TIMESTAMPTZ     NOT NULL DEFAULT now(),
--     updated_at          TIMESTAMPTZ     NOT NULL DEFAULT now()
-- );
-- transactions
CREATE TABLE IF NOT EXISTS transactions (
      id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      type            VARCHAR(30) NOT NULL,          -- P2P, SELF, REQUEST, ...
      status          VARCHAR(20) NOT NULL,          -- PENDING, RESERVED, COMPLETED, FAILED, CANCELLED
      amount          NUMERIC(20,4) NOT NULL,
      currency        VARCHAR(3) NOT NULL,
      from_wallet_id  UUID,                          -- null for top-up
      to_wallet_id    UUID,                          -- null for withdrawal
      from_user_id    UUID,
      to_user_id      UUID,
      description     TEXT,
      idempotency_key VARCHAR(100) UNIQUE,
      metadata        JSONB,
      created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      completed_at    TIMESTAMPTZ
);

-- transaction_legs (double-entry style inside this service)
CREATE TABLE IF NOT EXISTS transaction_legs (
      id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      transaction_id  UUID NOT NULL REFERENCES transactions(id),
      wallet_id       UUID NOT NULL,
      user_id         UUID NOT NULL,
      direction       VARCHAR(10) NOT NULL,          -- DEBIT / CREDIT
      amount          NUMERIC(20,4) NOT NULL,
      created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_transactions_from_user ON transactions(from_user_id, created_at DESC);
CREATE INDEX idx_transactions_to_user ON transactions(to_user_id, created_at DESC);
CREATE INDEX idx_transactions_status ON transactions(status);
CREATE TABLE IF NOT EXISTS outbox_event (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregatetype   VARCHAR(255) NOT NULL,   -- "transaction"
    aggregateid     VARCHAR(255) NOT NULL,   -- transactionId
    type            VARCHAR(255) NOT NULL,   -- e.g. "TransferRequested"
    payload         JSONB        NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS processed_event (
    event_id        UUID PRIMARY KEY,
    processed_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
