package com.cinema.identity.application.port.out;

import com.cinema.identity.domain.UserId;

/**
 * Output port for triggering identity-related notifications.
 *
 * <p>Requirements: 1.7, 3.6, 3.7
 */
public interface NotificationRequestPort {

    /**
     * Triggers a welcome notification for a newly registered user.
     *
     * @param userId the newly registered user's identifier
     */
    void notifyWelcome(UserId userId);

    /**
     * Triggers a security notification when a user's password is changed.
     *
     * @param userId the user's identifier
     */
    void notifyPasswordChanged(UserId userId);

    /**
     * Triggers a security notification when a user's profile is updated.
     *
     * @param userId the user's identifier
     */
    void notifyProfileChanged(UserId userId);
}
