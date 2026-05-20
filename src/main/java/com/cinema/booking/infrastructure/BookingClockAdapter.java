package com.cinema.booking.infrastructure;

import com.cinema.booking.application.port.out.ClockPort;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * System clock adapter for the Booking context.
 */
@Component
public class BookingClockAdapter implements ClockPort {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
