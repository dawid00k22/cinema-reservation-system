-- V2: Schedule Management schema — movies, cinema halls, seats, screenings, discount rules
-- Bounded Context: Schedule Management Context

CREATE SCHEMA IF NOT EXISTS schedule;

CREATE TABLE schedule.movies (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title           VARCHAR(255) NOT NULL,
    description     TEXT NOT NULL,
    duration_min    INT NOT NULL CHECK (duration_min BETWEEN 1 AND 600),
    genre           VARCHAR(50) NOT NULL,
    age_category    VARCHAR(10) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE schedule.cinema_halls (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(100) NOT NULL UNIQUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE schedule.seats (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cinema_hall_id  UUID NOT NULL REFERENCES schedule.cinema_halls(id),
    row_label       VARCHAR(10) NOT NULL,
    seat_number     INT NOT NULL,
    UNIQUE (cinema_hall_id, row_label, seat_number)
);

CREATE INDEX idx_seats_hall ON schedule.seats(cinema_hall_id);

CREATE TABLE schedule.screenings (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    movie_id        UUID NOT NULL REFERENCES schedule.movies(id),
    cinema_hall_id  UUID NOT NULL REFERENCES schedule.cinema_halls(id),
    start_time      TIMESTAMPTZ NOT NULL,
    end_time        TIMESTAMPTZ NOT NULL,
    base_price      NUMERIC(15,2) NOT NULL CHECK (base_price > 0),
    status          VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_screenings_hall_time ON schedule.screenings(cinema_hall_id, start_time, end_time);
CREATE INDEX idx_screenings_movie ON schedule.screenings(movie_id);
CREATE INDEX idx_screenings_start ON schedule.screenings(start_time);

CREATE TABLE schedule.discount_rules (
    ticket_type       VARCHAR(20) PRIMARY KEY,
    discount_fraction NUMERIC(4,3) NOT NULL CHECK (discount_fraction BETWEEN 0.0 AND 1.0),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
