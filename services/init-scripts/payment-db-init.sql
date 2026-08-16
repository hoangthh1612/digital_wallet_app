-- payment_orders
CREATE TABLE payment_orders (
        id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
        user_id         UUID NOT NULL,
        wallet_id       UUID NOT NULL,
        type            VARCHAR(30) NOT NULL,          -- TOPUP, WITHDRAWAL, MERCHANT_PAYMENT, BILL
        amount          NUMERIC(20,4) NOT NULL,
        currency        VARCHAR(3) NOT NULL,
        status          VARCHAR(20) NOT NULL,          -- PENDING, PROCESSING, SUCCESS, FAILED, CANCELLED
        payment_method  VARCHAR(30),                   -- BANK_TRANSFER, CARD, QR, etc.
        external_ref    VARCHAR(100),                  -- gateway transaction id
        idempotency_key VARCHAR(100) UNIQUE,
        metadata        JSONB,
        created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
        updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
        completed_at    TIMESTAMPTZ
);

-- gateway_transactions
CREATE TABLE gateway_transactions (
      id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
      payment_order_id UUID NOT NULL REFERENCES payment_orders(id),
      gateway         VARCHAR(50) NOT NULL,          -- VNPAY, STRIPE, BANK_API, ...
      gateway_txn_id  VARCHAR(100),
      request_payload JSONB,
      response_payload JSONB,
      status          VARCHAR(20),
      created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);