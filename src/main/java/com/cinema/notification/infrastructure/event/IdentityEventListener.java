package com.cinema.notification.infrastructure.event;

import com.cinema.identity.infrastructure.IdentityNotificationAdapter;
import com.cinema.notification.application.service.NotificationApplicationService;
import com.cinema.shared.infrastructure.event.DeadLetterStore;
import com.cinema.shared.infrastructure.event.RetryableEventListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Listens to Identity Context application events and delegates to the Notification service.
 * Extends {@link RetryableEventListener} for automatic retry and dead-letter handling.
 *
 * <p>Requirements: 1.7, 3.6, 3.7
 */
@Component
public class IdentityEventListener extends RetryableEventListener {

    private final NotificationApplicationService notificationService;

    public IdentityEventListener(NotificationApplicationService notificationService,
                                 DeadLetterStore deadLetterStore) {
        super(deadLetterStore);
        this.notificationService = notificationService;
    }

    @EventListener
    public void onWelcome(IdentityNotificationAdapter.NotifyWelcomeEvent event) {
        handleWithRetry(event, () ->
            notificationService.notifyWelcome(event.getUserId()));
    }

    @EventListener
    public void onPasswordChanged(IdentityNotificationAdapter.NotifyPasswordChangedEvent event) {
        handleWithRetry(event, () ->
            notificationService.notifyPasswordChanged(event.getUserId()));
    }

    @EventListener
    public void onProfileChanged(IdentityNotificationAdapter.NotifyProfileChangedEvent event) {
        handleWithRetry(event, () ->
            notificationService.notifyProfileChanged(event.getUserId()));
    }
}
