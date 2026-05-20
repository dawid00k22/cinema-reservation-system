package com.cinema.payment.domain;

import java.util.Objects;

/**
 * Value object wrapping the transaction identifier returned by the payment provider.
 */
public final class PaymentProviderTransactionId {

    private final String value;

    public PaymentProviderTransactionId(String value) {
        this.value = Objects.requireNonNull(value, "PaymentProviderTransactionId value must not be null");
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentProviderTransactionId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "PaymentProviderTransactionId{" + value + "}";
    }
}
