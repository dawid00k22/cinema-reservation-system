-- V1: Identity schema (H2-compatible with schema support)
CREATE SCHEMA IF NOT EXISTS identity;

CREATE TABLE identity.user_accounts (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    email           VARCHAR(254) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    first_name      VARCHAR(100),
    last_name       VARCHAR(100),
    role            VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_accounts_email ON identity.user_accounts(email);
