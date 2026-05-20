package com.cinema.payment.infrastructure;

import com.cinema.booking.application.port.in.ConfirmReservationPaymentUseCase;
import com.cinema.booking.domain.ReservationId;
import com.cinema.payment.application.port.out.BookingConfirmationPort;
import com.cinema.payment.domain.PaymentId;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;

/**
 * Adapter that calls the Booking Context's {@link ConfirmReservationPaymentUseCase}
 * in-process to confirm a reservation after payment acceptance.
 *
 * <p>Requirements: 11.2, 12.1
 */
@Component
public class BookingConfirmationAdapter implements BookingConfirmationPort {

    private final ConfirmReservationPaymentUseCase confirmReservationPaymentUseCase;

    public BookingConfirmationAdapter(ConfirmReservationPaymentUseCase confirmReservationPaymentUseCase) {
        this.confirmReservationPaymentUseCase = confirmReservationPaymentUseCase;
    }

    @Override
    public void confirmReservation(ReservationId reservationId, PaymentId paymentId, Money paidAmount) {
        confirmReservationPaymentUseCase.confirm(
            new ConfirmReservationPaymentUseCase.ConfirmPaymentCommand(
                reservationId,
                paymentId.value().toString(),
                paidAmount
            )
        );
    }
}
