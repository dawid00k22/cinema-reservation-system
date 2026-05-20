package com.cinema.notification.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object wrapping a UUID that uniquely identifies a {@link Notification}.
 */
public final class NotificationId {

    private final UUID value;

    public NotificationId(UUID value) {
        this.value = Objects.requireNonNull(value, "NotificationId value must not be null");
    }

    public static NotificationId generate() {
        return new NotificationId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NotificationId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "NotificationId{" + value + "}";
    }
}
