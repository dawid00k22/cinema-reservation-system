package com.cinema.booking.application.port.in;

import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.SeatSelection;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.shared.domain.Money;

import java.time.Instant;
import java.util.List;

/**
 * Input port for creating a new reservation.
 *
 * <p>Requirements: 8.1–8.8
 */
public interface CreateReservationUseCase {

    CreateReservationResult create(CreateReservationCommand command);

    record CreateReservationCommand(
        UserId userId,
        ScreeningId screeningId,
        List<SeatSelection> seats
    ) {}

    record CreateReservationResult(
        ReservationId reservationId,
        Money totalPrice,
        Instant expiresAt,
        PaymentRequestPort.PaymentInitData paymentInitData
    ) {}
}
