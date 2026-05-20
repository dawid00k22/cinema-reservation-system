package com.cinema.identity.infrastructure;

import com.cinema.identity.application.port.out.NotificationRequestPort;
import com.cinema.identity.domain.UserId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Infrastructure adapter implementing {@link NotificationRequestPort} for the Identity Context.
 *
 * <p>Publishes Spring {@link ApplicationEventPublisher} events that will be consumed by the
 * Notification Context in Task 19. This keeps the Identity Context decoupled from the
 * Notification Context.
 *
 * <p>Requirements: 1.7, 3.6, 3.7, 15.4
 */
@Component
public class IdentityNotificationAdapter implements NotificationRequestPort {

    private final ApplicationEventPublisher eventPublisher;

    public IdentityNotificationAdapter(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void notifyWelcome(UserId userId) {
        eventPublisher.publishEvent(new NotifyWelcomeEvent(this, userId));
    }

    @Override
    public void notifyPasswordChanged(UserId userId) {
        eventPublisher.publishEvent(new NotifyPasswordChangedEvent(this, userId));
    }

    @Override
    public void notifyProfileChanged(UserId userId) {
        eventPublisher.publishEvent(new NotifyProfileChangedEvent(this, userId));
    }

    // -------------------------------------------------------------------------
    // Inner event classes (consumed by NotificationContext in Task 19)
    // -------------------------------------------------------------------------

    /**
     * Spring application event fired when a new user registers.
     */
    public static class NotifyWelcomeEvent extends org.springframework.context.ApplicationEvent {
        private final UserId userId;

        public NotifyWelcomeEvent(Object source, UserId userId) {
            super(source);
            this.userId = userId;
        }

        public UserId getUserId() {
            return userId;
        }
    }

    /**
     * Spring application event fired when a user changes their password.
     */
    public static class NotifyPasswordChangedEvent extends org.springframework.context.ApplicationEvent {
        private final UserId userId;

        public NotifyPasswordChangedEvent(Object source, UserId userId) {
            super(source);
            this.userId = userId;
        }

        public UserId getUserId() {
            return userId;
        }
    }

    /**
     * Spring application event fired when a user updates their profile.
     */
    public static class NotifyProfileChangedEvent extends org.springframework.context.ApplicationEvent {
        private final UserId userId;

        public NotifyProfileChangedEvent(Object source, UserId userId) {
            super(source);
            this.userId = userId;
        }

        public UserId getUserId() {
            return userId;
        }
    }
}
