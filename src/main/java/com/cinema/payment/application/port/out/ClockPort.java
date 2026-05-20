package com.cinema.payment.application.port.out;

import java.time.Instant;

/**
 * Output port providing the current time for the Payment Context.
 */
public interface ClockPort {

    Instant now();
}
