package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;

import java.time.Instant;
import java.util.Objects;

/**
 * Value object representing the time interval of a screening.
 * endTime must be strictly after startTime.
 */
public final class ScreeningTime {

    private final Instant startTime;
    private final Instant endTime;

    public ScreeningTime(Instant startTime, Instant endTime) {
        Objects.requireNonNull(startTime, "startTime must not be null");
        Objects.requireNonNull(endTime, "endTime must not be null");
        if (!endTime.isAfter(startTime)) {
            throw new ValidationException(
                "Screening endTime must be after startTime");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Instant startTime() {
        return startTime;
    }

    public Instant endTime() {
        return endTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScreeningTime that)) return false;
        return Objects.equals(startTime, that.startTime)
            && Objects.equals(endTime, that.endTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTime, endTime);
    }

    @Override
    public String toString() {
        return "ScreeningTime{" + startTime + " -> " + endTime + "}";
    }
}
