package com.cinema.payment.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.shared.domain.Money;

/**
 * Input port for handling payment gateway callbacks.
 *
 * <p>Requirements: 11.2–11.4
 */
public interface HandlePaymentCallbackUseCase {

    void handle(PaymentCallbackCommand command);

    record PaymentCallbackCommand(
        String providerTransactionId,
        ReservationId reservationId,
        boolean success,
        Money amount
    ) {}
}
