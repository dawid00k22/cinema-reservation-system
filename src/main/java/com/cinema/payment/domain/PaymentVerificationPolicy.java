package com.cinema.payment.domain;

import com.cinema.booking.domain.ReservationId;

/**
 * Domain service that validates payment callback authenticity by checking
 * that the received ReservationId matches the expected one.
 *
 * <p>Requirements: 11.3
 */
public class PaymentVerificationPolicy {

    /**
     * Returns true if the received reservation ID matches the expected one.
     */
    public boolean isValidCallback(ReservationId expected, ReservationId received) {
        return expected.equals(received);
    }
}
