package com.cinema.payment.domain;

/**
 * Domain service that enforces valid payment status transitions.
 *
 * <p>Requirements: 11.5–11.9
 */
public class PaymentStatusPolicy {

    /**
     * Returns true if transitioning from {@code current} to {@code target} is allowed.
     */
    public boolean canTransitionTo(PaymentStatus current, PaymentStatus target) {
        return switch (current) {
            case PENDING -> target == PaymentStatus.ACCEPTED
                || target == PaymentStatus.REJECTED
                || target == PaymentStatus.CANCELLED;
            case ACCEPTED -> target == PaymentStatus.REFUNDED;
            default -> false;
        };
    }
}
