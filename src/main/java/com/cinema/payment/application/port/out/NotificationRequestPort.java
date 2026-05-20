package com.cinema.payment.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.domain.PaymentId;

/**
 * Output port for sending payment-related notifications to the Notification Context.
 *
 * <p>Requirements: 11.10, 11.11
 */
public interface NotificationRequestPort {

    void notifyPaymentAccepted(UserId userId, PaymentId paymentId, ReservationId reservationId);

    void notifyPaymentRejected(UserId userId, PaymentId paymentId, ReservationId reservationId);

    void notifyPaymentRefunded(UserId userId, PaymentId paymentId);
}
