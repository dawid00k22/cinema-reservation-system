package com.cinema.notification.application.port.out;

import java.time.Instant;

/**
 * Output port providing the current time for the Notification Context.
 */
public interface ClockPort {

    Instant now();
}
