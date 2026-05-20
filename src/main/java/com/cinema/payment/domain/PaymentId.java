package com.cinema.payment.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a unique identifier for a Payment.
 */
public final class PaymentId {

    private final UUID value;

    public PaymentId(UUID value) {
        this.value = Objects.requireNonNull(value, "PaymentId value must not be null");
    }

    public static PaymentId generate() {
        return new PaymentId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "PaymentId{" + value + "}";
    }
}
