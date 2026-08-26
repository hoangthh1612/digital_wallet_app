-- linked payment_methods to user
CREATE TABLE IF NOT EXISTS payment_methods (
          id                           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
          user_id                      UUID NOT NULL,
          wallet_id                    UUID,
          type                         VARCHAR(30) NOT NULL,
          provider                     VARCHAR(50) NOT NULL,
          provider_code                VARCHAR(20),
          provider_link_id             VARCHAR(64),
          link_token                   VARCHAR(64),
          account_number_masked        VARCHAR(100),
          account_holder_name          VARCHAR(150),
          status                       VARCHAR(20) NOT NULL DEFAULT 'PENDING',
--           metadata                     JSONB,
          created_at                   TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
          activated_at                 TIMESTAMPTZ,
          revoked_at                   TIMESTAMPTZ
);

CREATE INDEX idx_payment_methods_user_id ON payment_methods(user_id);
--
CREATE TABLE IF NOT EXISTS payment_orders (
        id                          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        transaction_id              UUID NOT NULL UNIQUE,
        wallet_id                   UUID NOT NULL,
        type                        VARCHAR(20) NOT NULL,
        amount                      DECIMAL(20,4) NOT NULL CHECK (amount > 0),
        currency                    VARCHAR(3) NOT NULL DEFAULT 'VND',
        status                      VARCHAR(20) NOT NULL,
        provider                    VARCHAR(50) NOT NULL,
        payment_method_id           UUID REFERENCES payment_methods(id),
        external_transaction_ref    VARCHAR(100),
        account_number_masked       VARCHAR(50),
        account_holder_name         VARCHAR(150),
        failure_reason              VARCHAR(255),
        metadata                    JSONB,
        created_at                  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
        updated_at                  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
        completed_at                TIMESTAMPTZ
);

CREATE INDEX idx_payment_orders_status ON payment_orders(status);
CREATE INDEX idx_payment_orders_provider_status ON payment_orders(provider, status);
CREATE INDEX idx_payment_orders_created_at ON payment_orders(created_at DESC);

CREATE TABLE IF NOT EXISTS outbox_event (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregate_type   VARCHAR(255) NOT NULL,   -- "transaction"
    aggregate_id     VARCHAR(255) NOT NULL,   -- transactionId
    type            VARCHAR(255) NOT NULL,   -- e.g. "TransferRequested"
    payload         JSONB        NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
    );

CREATE TABLE IF NOT EXISTS processed_event (
   event_id        UUID PRIMARY KEY,
   processed_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);