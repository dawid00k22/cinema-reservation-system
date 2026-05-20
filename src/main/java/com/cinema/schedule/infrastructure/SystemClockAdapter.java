package com.cinema.schedule.infrastructure;

import com.cinema.schedule.application.port.out.ClockPort;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Infrastructure adapter providing the current system time.
 */
@Component
public class SystemClockAdapter implements ClockPort {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
