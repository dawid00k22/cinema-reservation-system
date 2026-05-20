package com.cinema.payment.domain;

import com.cinema.shared.domain.DomainException;

/**
 * Thrown when a payment cannot be cancelled due to its current status.
 * Maps to HTTP 409 Conflict.
 */
public class PaymentNotCancellableException extends DomainException {

    public PaymentNotCancellableException(String message) {
        super(message);
    }

    public static PaymentNotCancellableException forStatus(PaymentStatus status) {
        return new PaymentNotCancellableException(
            "Payment cannot be cancelled in status: " + status);
    }
}
