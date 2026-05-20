package com.cinema.notification.infrastructure;

import com.cinema.notification.application.port.out.ClockPort;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * System-clock adapter for the Notification Context.
 */
@Component
public class NotificationClockAdapter implements ClockPort {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
