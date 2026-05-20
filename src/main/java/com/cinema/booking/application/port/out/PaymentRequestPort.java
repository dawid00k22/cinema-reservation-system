package com.cinema.booking.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.Money;

/**
 * Output port for initiating payment for a reservation.
 */
public interface PaymentRequestPort {

    PaymentInitData initiatePayment(ReservationId reservationId, UserId userId, Money amount);

    /**
     * Data returned after initiating a payment.
     */
    record PaymentInitData(String paymentLink, String transactionId) {}
}
