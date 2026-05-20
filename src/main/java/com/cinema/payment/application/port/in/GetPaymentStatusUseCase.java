package com.cinema.payment.application.port.in;

import com.cinema.payment.domain.PaymentId;
import com.cinema.payment.domain.PaymentStatus;

/**
 * Input port for querying the current status of a payment.
 *
 * <p>Requirements: 11.5
 */
public interface GetPaymentStatusUseCase {

    PaymentStatus getStatus(PaymentId paymentId);
}
