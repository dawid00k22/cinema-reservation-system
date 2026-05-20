-- V3: Booking schema (H2-compatible)
CREATE TABLE reservations (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    user_id         UUID NOT NULL,
    screening_id    UUID NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_price     DECIMAL(15,2) NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reservations_user ON reservations(user_id);
CREATE INDEX idx_reservations_screening ON reservations(screening_id);
CREATE INDEX idx_reservations_status_expires ON reservations(status, expires_at);

CREATE TABLE reserved_seats (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    reservation_id  UUID NOT NULL REFERENCES reservations(id),
    seat_id         UUID NOT NULL,
    ticket_type     VARCHAR(20) NOT NULL,
    final_price     DECIMAL(15,2) NOT NULL,
    UNIQUE (reservation_id, seat_id)
);

CREATE INDEX idx_reserved_seats_reservation ON reserved_seats(reservation_id);

CREATE TABLE tickets (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    reservation_id  UUID NOT NULL UNIQUE REFERENCES reservations(id),
    user_id         UUID NOT NULL,
    screening_id    UUID NOT NULL,
    qr_code_data    CLOB NOT NULL,
    qr_code_image   CLOB,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tickets_user ON tickets(user_id);
CREATE INDEX idx_tickets_reservation ON tickets(reservation_id);

CREATE TABLE ticket_seats (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    ticket_id       UUID NOT NULL REFERENCES tickets(id),
    seat_id         UUID NOT NULL,
    row_label       VARCHAR(10) NOT NULL,
    seat_number     INT NOT NULL,
    ticket_type     VARCHAR(20) NOT NULL,
    final_price     DECIMAL(15,2) NOT NULL
);

CREATE INDEX idx_ticket_seats_ticket ON ticket_seats(ticket_id);
