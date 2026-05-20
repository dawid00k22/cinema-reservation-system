package com.cinema.payment.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.payment.domain.PaymentId;
import com.cinema.shared.domain.Money;

/**
 * Output port for notifying the Booking Context that a payment has been accepted.
 *
 * <p>Requirements: 11.2, 12.1
 */
public interface BookingConfirmationPort {

    void confirmReservation(ReservationId reservationId, PaymentId paymentId, Money paidAmount);
}
