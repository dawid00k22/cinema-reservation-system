package com.cinema.payment.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.domain.PaymentId;
import com.cinema.shared.domain.Money;

/**
 * Input port for creating a new payment for a reservation.
 *
 * <p>Requirements: 11.1
 */
public interface CreatePaymentUseCase {

    CreatePaymentResult create(CreatePaymentCommand command);

    record CreatePaymentCommand(
        ReservationId reservationId,
        UserId userId,
        Money amount
    ) {}

    record CreatePaymentResult(
        PaymentId paymentId,
        String paymentLink
    ) {}
}
