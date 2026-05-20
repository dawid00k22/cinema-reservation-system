package com.cinema.shared.domain;

import java.time.Instant;

/**
 * Port (interface) for obtaining the current time.
 * Allows the domain and application layers to remain independent of
 * the system clock, enabling deterministic testing.
 */
public interface ClockPort {

    /**
     * Returns the current instant in UTC.
     */
    Instant now();
}
