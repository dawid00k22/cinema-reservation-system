package com.cinema.payment.application.port.in;

import com.cinema.identity.domain.UserId;
import com.cinema.payment.domain.PaymentId;

/**
 * Input port for cancelling a pending payment.
 *
 * <p>Requirements: 11.6, 11.7
 */
public interface CancelPaymentUseCase {

    void cancel(PaymentId paymentId, UserId requestingUserId);
}
