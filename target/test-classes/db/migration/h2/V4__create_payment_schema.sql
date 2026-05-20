-- V4: Payment schema (H2-compatible with schema support)
CREATE SCHEMA IF NOT EXISTS payment;

CREATE TABLE payment.payments (
    id                      UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    reservation_id          UUID NOT NULL UNIQUE,
    user_id                 UUID NOT NULL,
    amount                  DECIMAL(15,2) NOT NULL,
    status                  VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    provider_transaction_id VARCHAR(255),
    payment_link            CLOB,
    created_at              TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_reservation ON payment.payments(reservation_id);
CREATE INDEX idx_payments_user ON payment.payments(user_id);

CREATE TABLE payment.payment_transactions (
    id                  UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    payment_id          UUID NOT NULL REFERENCES payment.payments(id),
    type                VARCHAR(20) NOT NULL,
    amount              DECIMAL(15,2) NOT NULL,
    provider_response   CLOB,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payment_transactions_payment ON payment.payment_transactions(payment_id);
