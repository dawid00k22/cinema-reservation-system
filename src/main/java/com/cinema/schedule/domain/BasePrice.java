package com.cinema.schedule.domain;

import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.ValidationException;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing the base price of a screening.
 * Must be between 0.01 and 999,999,999.99 inclusive.
 * Uses Money internally for storage.
 */
public final class BasePrice {

    private static final BigDecimal MIN = new BigDecimal("0.01");
    private static final BigDecimal MAX = new BigDecimal("999999999.99");

    private final Money money;

    public BasePrice(BigDecimal amount) {
        Objects.requireNonNull(amount, "BasePrice amount must not be null");
        if (amount.compareTo(MIN) < 0) {
            throw new ValidationException(
                "BasePrice must be at least 0.01, got: " + amount);
        }
        if (amount.compareTo(MAX) > 0) {
            throw new ValidationException(
                "BasePrice must not exceed 999,999,999.99, got: " + amount);
        }
        this.money = new Money(amount);
    }

    public BigDecimal amount() {
        return money.getAmount();
    }

    public Money money() {
        return money;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BasePrice that)) return false;
        return Objects.equals(money, that.money);
    }

    @Override
    public int hashCode() {
        return Objects.hash(money);
    }

    @Override
    public String toString() {
        return "BasePrice{" + money + "}";
    }
}
