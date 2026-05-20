-- V4: Payment schema — payments, payment transactions
-- Bounded Context: Payment Context

CREATE SCHEMA IF NOT EXISTS payment;

CREATE TABLE payment.payments (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reservation_id          UUID NOT NULL UNIQUE,
    user_id                 UUID NOT NULL,
    amount                  NUMERIC(15,2) NOT NULL,
    status                  VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    provider_transaction_id VARCHAR(255),
    payment_link            TEXT,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_payments_reservation ON payment.payments(reservation_id);
CREATE INDEX idx_payments_user ON payment.payments(user_id);

CREATE TABLE payment.payment_transactions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id          UUID NOT NULL REFERENCES payment.payments(id),
    type                VARCHAR(20) NOT NULL,
    amount              NUMERIC(15,2) NOT NULL,
    provider_response   JSONB,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_payment_transactions_payment ON payment.payment_transactions(payment_id);
