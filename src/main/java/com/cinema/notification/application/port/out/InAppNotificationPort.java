package com.cinema.notification.application.port.out;

import com.cinema.notification.domain.Notification;

/**
 * Output port for delivering an in-app notification to the user.
 *
 * <p>The default adapter simply logs the delivery.
 */
public interface InAppNotificationPort {

    void deliver(Notification notification);
}
