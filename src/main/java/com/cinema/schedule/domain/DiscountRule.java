package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing a discount rule for a specific ticket type.
 * The fraction must be between 0.0 and 1.0 inclusive.
 */
public final class DiscountRule {

    private final TicketType ticketType;
    private final BigDecimal fraction;

    public DiscountRule(TicketType ticketType, BigDecimal fraction) {
        Objects.requireNonNull(ticketType, "TicketType must not be null");
        Objects.requireNonNull(fraction, "Discount fraction must not be null");
        if (fraction.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException(
                "Discount fraction must not be negative, got: " + fraction);
        }
        if (fraction.compareTo(BigDecimal.ONE) > 0) {
            throw new ValidationException(
                "Discount fraction must not exceed 1.0, got: " + fraction);
        }
        this.ticketType = ticketType;
        this.fraction = fraction;
    }

    public TicketType ticketType() {
        return ticketType;
    }

    public BigDecimal fraction() {
        return fraction;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DiscountRule that)) return false;
        return ticketType == that.ticketType
            && Objects.equals(fraction, that.fraction);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketType, fraction);
    }

    @Override
    public String toString() {
        return "DiscountRule{" + ticketType + ", " + fraction + "}";
    }
}
