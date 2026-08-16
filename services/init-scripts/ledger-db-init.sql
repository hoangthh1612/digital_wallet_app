-- ledger_entries (append-only)
CREATE TABLE ledger_entries (
                                id              BIGSERIAL PRIMARY KEY,
                                entry_id        UUID NOT NULL UNIQUE DEFAULT gen_random_uuid(),
                                transaction_id  UUID NOT NULL,
                                wallet_id       UUID NOT NULL,
                                user_id         UUID NOT NULL,
                                direction       VARCHAR(10) NOT NULL,          -- DEBIT / CREDIT
                                amount          NUMERIC(20,4) NOT NULL,
                                currency        VARCHAR(3) NOT NULL,
                                balance_after   NUMERIC(20,4),                 -- optional snapshot
                                description     TEXT,
                                created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()