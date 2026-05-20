package com.cinema.payment.infrastructure;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.payment.application.port.out.NotificationRequestPort;
import com.cinema.payment.domain.PaymentId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Notification adapter for the Payment Context.
 * Logs notifications (full notification integration is handled by the Notification Context).
 *
 * <p>Requirements: 11.10, 11.11
 */
@Component
public class PaymentNotificationAdapter implements NotificationRequestPort {

    private static final Logger log = LoggerFactory.getLogger(PaymentNotificationAdapter.class);

    @Override
    public void notifyPaymentAccepted(UserId userId, PaymentId paymentId,
                                      ReservationId reservationId) {
        log.info("Payment accepted notification: userId={}, paymentId={}, reservationId={}",
            userId, paymentId.value(), reservationId.value());
    }

    @Override
    public void notifyPaymentRejected(UserId userId, PaymentId paymentId,
                                      ReservationId reservationId) {
        log.info("Payment rejected notification: userId={}, paymentId={}, reservationId={}",
            userId, paymentId.value(), reservationId.value());
    }

    @Override
    public void notifyPaymentRefunded(UserId userId, PaymentId paymentId) {
        log.info("Payment refunded notification: userId={}, paymentId={}",
            userId, paymentId.value());
    }
}
