package com.cinema.booking.application.port.out;

import java.time.Instant;

/**
 * Output port providing the current time for the Booking context.
 */
public interface ClockPort {

    Instant now();
}
