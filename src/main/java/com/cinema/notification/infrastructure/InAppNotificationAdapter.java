package com.cinema.notification.infrastructure;

import com.cinema.notification.application.port.out.InAppNotificationPort;
import com.cinema.notification.domain.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Log-only adapter for in-app notification delivery.
 *
 * <p>In a production system this would push via WebSocket or REST polling.
 */
@Component
public class InAppNotificationAdapter implements InAppNotificationPort {

    private static final Logger log = LoggerFactory.getLogger(InAppNotificationAdapter.class);

    @Override
    public void deliver(Notification notification) {
        log.info("IN-APP NOTIFICATION delivered: id={}, userId={}, type={}, subject={}",
            notification.getId().value(),
            notification.getUserId().value(),
            notification.getType(),
            notification.getSubject());
    }
}
