package com.cinema.payment.application.port.in;

import com.cinema.identity.domain.UserId;
import com.cinema.payment.domain.PaymentId;

/**
 * Input port for refunding an accepted payment.
 *
 * <p>Requirements: 11.8, 11.9
 */
public interface RefundPaymentUseCase {

    void refund(PaymentId paymentId, UserId requestingUserId);
}
