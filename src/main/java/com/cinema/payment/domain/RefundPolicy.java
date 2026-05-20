package com.cinema.payment.domain;

/**
 * Domain service that determines whether a payment is eligible for refund.
 * Only ACCEPTED payments can be refunded.
 *
 * <p>Requirements: 11.8
 */
public class RefundPolicy {

    /**
     * Returns true only if the payment status is ACCEPTED.
     */
    public boolean isEligibleForRefund(PaymentStatus status) {
        return status == PaymentStatus.ACCEPTED;
    }
}
