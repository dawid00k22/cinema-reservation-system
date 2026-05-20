package com.cinema.shared.infrastructure;

import com.cinema.shared.domain.ClockPort;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Infrastructure adapter for {@link ClockPort} that delegates to the real system clock.
 * Registered as a Spring bean so it can be injected wherever {@link ClockPort} is required.
 */
@Component
public class SystemClock implements ClockPort {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
