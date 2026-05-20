package com.cinema.notification.application.port.in;

import com.cinema.identity.domain.UserId;
import com.cinema.notification.domain.NotificationId;

/**
 * Use case for marking a notification as read.
 *
 * <p>Requirements: 14.3, 14.4
 */
public interface MarkNotificationReadUseCase {

    void markRead(NotificationId notificationId, UserId requestingUserId);
}
