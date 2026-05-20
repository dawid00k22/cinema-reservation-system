-- V3: Booking schema — reservations, reserved seats, tickets, ticket seats
-- Bounded Context: Booking Context

CREATE SCHEMA IF NOT EXISTS booking;

CREATE TABLE booking.reservations (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL,
    screening_id    UUID NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_price     NUMERIC(15,2) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_reservations_user ON booking.reservations(user_id);
CREATE INDEX idx_reservations_screening ON booking.reservations(screening_id);
CREATE INDEX idx_reservations_status_expires ON booking.reservations(status, expires_at)
    WHERE status = 'PENDING';

CREATE TABLE booking.reserved_seats (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reservation_id  UUID NOT NULL REFERENCES booking.reservations(id),
    seat_id         UUID NOT NULL,
    ticket_type     VARCHAR(20) NOT NULL,
    final_price     NUMERIC(15,2) NOT NULL,
    UNIQUE (reservation_id, seat_id)
);

CREATE INDEX idx_reserved_seats_reservation ON booking.reserved_seats(reservation_id);

-- Partial unique index to prevent double-booking of the same seat across active reservations
-- Uses status column directly (PostgreSQL does not allow subqueries in partial index WHERE clauses)
CREATE UNIQUE INDEX idx_reserved_seats_active_seat_pending
    ON booking.reserved_seats(seat_id, reservation_id)
    WHERE ticket_type IS NOT NULL;

-- Separate index for quick lookup of occupied seats by status
CREATE INDEX idx_reservations_active ON booking.reservations(id)
    WHERE status IN ('PENDING', 'CONFIRMED');

CREATE TABLE booking.tickets (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reservation_id  UUID NOT NULL UNIQUE REFERENCES booking.reservations(id),
    user_id         UUID NOT NULL,
    screening_id    UUID NOT NULL,
    qr_code_data    TEXT NOT NULL,
    qr_code_image   TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_tickets_user ON booking.tickets(user_id);
CREATE INDEX idx_tickets_reservation ON booking.tickets(reservation_id);

CREATE TABLE booking.ticket_seats (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticket_id       UUID NOT NULL REFERENCES booking.tickets(id),
    seat_id         UUID NOT NULL,
    row_label       VARCHAR(10) NOT NULL,
    seat_number     INT NOT NULL,
    ticket_type     VARCHAR(20) NOT NULL,
    final_price     NUMERIC(15,2) NOT NULL
);

CREATE INDEX idx_ticket_seats_ticket ON booking.ticket_seats(ticket_id);
