package com.cinema.notification.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.domain.PaymentId;

/**
 * Use case for registering a payment confirmation notification.
 *
 * <p>Requirements: 11.10
 */
public interface RegisterPaymentConfirmationUseCase {

    void register(UserId userId, PaymentId paymentId, ReservationId reservationId);
}
