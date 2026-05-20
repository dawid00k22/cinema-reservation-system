package com.cinema.shared.domain;

/**
 * Thrown when a payment cannot be cancelled due to its current status.
 * Sub-type of {@link ConflictException}. Maps to HTTP 409 Conflict.
 */
public class PaymentNotCancellableException extends ConflictException {

    public PaymentNotCancellableException(String paymentId, String currentStatus) {
        super(String.format(
            "Payment '%s' cannot be cancelled in status '%s'",
            paymentId, currentStatus));
    }

    public PaymentNotCancellableException(String message) {
        super(message);
    }
}
