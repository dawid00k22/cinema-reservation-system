package com.cinema.schedule.domain;

import java.util.Objects;

/**
 * Entity representing a physical seat in a cinema hall.
 */
public class Seat {

    private final SeatId id;
    private final CinemaHallId cinemaHallId;
    private final String rowLabel;
    private final int seatNumber;

    public Seat(SeatId id, CinemaHallId cinemaHallId, String rowLabel, int seatNumber) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.cinemaHallId = Objects.requireNonNull(cinemaHallId, "cinemaHallId must not be null");
        this.rowLabel = Objects.requireNonNull(rowLabel, "rowLabel must not be null");
        this.seatNumber = seatNumber;
    }

    public SeatId getId() {
        return id;
    }

    public CinemaHallId getCinemaHallId() {
        return cinemaHallId;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public int getSeatNumber() {
        return seatNumber;
    }
}
