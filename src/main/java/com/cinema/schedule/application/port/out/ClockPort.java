package com.cinema.schedule.application.port.out;

import java.time.Instant;

/**
 * Output port providing the current time (Schedule Management Context).
 */
public interface ClockPort {

    Instant now();
}
