package com.cinema.notification.domain;

/**
 * Categorises the purpose of a {@link Notification}.
 *
 * <p>Requirements: 1.7, 3.6, 3.7, 9.4, 10.6, 11.10, 11.11, 12.6
 */
public enum NotificationType {
    WELCOME,
    SECURITY_PROFILE_CHANGE,
    SECURITY_PASSWORD_CHANGE,
    RESERVATION_CANCELLED,
    RESERVATION_EXPIRED,
    RESERVATION_CONFIRMED,
    PAYMENT_ACCEPTED,
    PAYMENT_REJECTED,
    TICKET_READY
}
