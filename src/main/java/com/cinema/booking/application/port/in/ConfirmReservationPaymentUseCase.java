package com.cinema.booking.application.port.in;

import com.cinema.booking.domain.ReservationId;
import com.cinema.shared.domain.Money;

/**
 * Input port for confirming a reservation after payment acceptance.
 *
 * <p>Requirements: 12.1–12.9
 */
public interface ConfirmReservationPaymentUseCase {

    void confirm(ConfirmPaymentCommand command);

    record ConfirmPaymentCommand(
        ReservationId reservationId,
        String paymentId,
        Money paidAmount
    ) {}
}
