package com.cinema.notification.infrastructure.event;

import com.cinema.notification.application.service.NotificationApplicationService;
import com.cinema.payment.domain.PaymentAccepted;
import com.cinema.payment.domain.PaymentRejected;
import com.cinema.shared.infrastructure.event.DeadLetterStore;
import com.cinema.shared.infrastructure.event.RetryableEventListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listens to Payment Context domain events and delegates to the Notification service.
 * Extends {@link RetryableEventListener} for automatic retry and dead-letter handling.
 *
 * <p>Requirements: 11.10, 11.11
 */
@Component
public class PaymentEventListener extends RetryableEventListener {

    private final NotificationApplicationService notificationService;

    public PaymentEventListener(NotificationApplicationService notificationService,
                                DeadLetterStore deadLetterStore) {
        super(deadLetterStore);
        this.notificationService = notificationService;
    }

    @EventListener
    public void onPaymentAccepted(PaymentAccepted event) {
        handleWithRetry(event, () ->
            notificationService.register(event.userId(), event.paymentId(), event.reservationId()));
    }

    @EventListener
    public void onPaymentRejected(PaymentRejected event) {
        handleWithRetry(event, () ->
            notificationService.notifyPaymentRejected(
                event.userId(), event.paymentId(), event.reservationId()));
    }
}
