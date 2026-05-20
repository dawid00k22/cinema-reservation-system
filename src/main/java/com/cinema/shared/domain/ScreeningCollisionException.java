package com.cinema.shared.domain;

/**
 * Thrown when a new screening's time interval overlaps with an existing screening
 * in the same cinema hall.
 * Sub-type of {@link ConflictException}. Maps to HTTP 409 Conflict.
 */
public class ScreeningCollisionException extends ConflictException {

    public ScreeningCollisionException(String cinemaHallId, String startTime, String endTime) {
        super(String.format(
            "Screening collision detected in hall '%s' for time slot [%s, %s)",
            cinemaHallId, startTime, endTime));
    }

    public ScreeningCollisionException(String message) {
        super(message);
    }
}
