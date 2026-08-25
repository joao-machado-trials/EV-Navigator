CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE payments (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id  UUID NOT NULL UNIQUE,
    user_id     VARCHAR(255) NOT NULL,
    amount      NUMERIC(10,2) NOT NULL,
    currency    VARCHAR(3) NOT NULL DEFAULT 'EUR',
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_payments_booking ON payments(booking_id);
