CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE bookings (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    station_id      UUID NOT NULL,
    user_id         VARCHAR(255) NOT NULL,
    start_time      TIMESTAMPTZ NOT NULL,
    end_time        TIMESTAMPTZ NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    estimated_cost  NUMERIC(10,2),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_bookings_user ON bookings(user_id);
CREATE INDEX idx_bookings_station ON bookings(station_id);

CREATE TABLE station_view (
    station_id      UUID PRIMARY KEY,
    name            VARCHAR(255),
    connector_type  VARCHAR(20),
    status          VARCHAR(20),
    price_per_kwh   NUMERIC(10,4)
);
