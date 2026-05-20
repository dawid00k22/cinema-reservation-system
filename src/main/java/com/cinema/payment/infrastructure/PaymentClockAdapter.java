package com.cinema.payment.infrastructure;

import com.cinema.payment.application.port.out.ClockPort;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Clock adapter for the Payment Context using the system clock.
 */
@Component
public class PaymentClockAdapter implements ClockPort {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
