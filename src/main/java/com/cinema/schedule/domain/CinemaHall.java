package com.cinema.schedule.domain;

import java.util.List;
import java.util.Objects;

/**
 * Aggregate root representing a cinema hall with its seat layout.
 *
 * <p>Requirements: 5.1, 5.7
 */
public class CinemaHall {

    private final CinemaHallId id;
    private final String name;
    private final List<Seat> seats;

    private CinemaHall(CinemaHallId id, String name, List<Seat> seats) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.seats = List.copyOf(Objects.requireNonNull(seats, "seats must not be null"));
    }

    /**
     * Factory method creating a new CinemaHall with a generated id.
     */
    public static CinemaHall create(String name, List<Seat> seats) {
        return new CinemaHall(CinemaHallId.generate(), name, seats);
    }

    /**
     * Reconstitutes a CinemaHall from persisted state.
     */
    public static CinemaHall reconstitute(CinemaHallId id, String name, List<Seat> seats) {
        return new CinemaHall(id, name, seats);
    }

    public CinemaHallId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Seat> getSeats() {
        return seats;
    }
}
