package com.cinema.shared.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the {@link Money} value object.
 */
@DisplayName("Money value object")
class MoneyTest {

    @Test
    @DisplayName("constructs with exactly 2 decimal places")
    void constructsWithTwoDecimalPlaces() {
        Money money = new Money(new BigDecimal("10.5"));
        assertThat(money.getAmount()).isEqualByComparingTo(new BigDecimal("10.50"));
        assertThat(money.getAmount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("rounds to 2 decimal places using HALF_UP")
    void roundsHalfUp() {
        Money money = new Money(new BigDecimal("10.555"));
        assertThat(money.getAmount()).isEqualByComparingTo(new BigDecimal("10.56"));
    }

    @Test
    @DisplayName("rounds down when appropriate")
    void roundsDown() {
        Money money = new Money(new BigDecimal("10.554"));
        assertThat(money.getAmount()).isEqualByComparingTo(new BigDecimal("10.55"));
    }

    @Test
    @DisplayName("rejects null amount")
    void rejectsNullAmount() {
        assertThatThrownBy(() -> new Money(null, Currency.getInstance("PLN")))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("rejects null currency")
    void rejectsNullCurrency() {
        assertThatThrownBy(() -> new Money(BigDecimal.TEN, null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("rejects negative amount")
    void rejectsNegativeAmount() {
        assertThatThrownBy(() -> new Money(new BigDecimal("-0.01")))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("negative");
    }

    @Test
    @DisplayName("accepts zero amount")
    void acceptsZeroAmount() {
        Money money = new Money(BigDecimal.ZERO);
        assertThat(money.isZero()).isTrue();
    }

    @Test
    @DisplayName("adds two Money values correctly")
    void addsTwoMoneyValues() {
        Money a = Money.of(new BigDecimal("10.50"));
        Money b = Money.of(new BigDecimal("5.25"));
        Money result = a.add(b);
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("15.75"));
        assertThat(result.getAmount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("subtracts two Money values correctly")
    void subtractsTwoMoneyValues() {
        Money a = Money.of(new BigDecimal("10.50"));
        Money b = Money.of(new BigDecimal("5.25"));
        Money result = a.subtract(b);
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("5.25"));
    }

    @Test
    @DisplayName("rejects subtraction resulting in negative value")
    void rejectsNegativeSubtraction() {
        Money a = Money.of(new BigDecimal("5.00"));
        Money b = Money.of(new BigDecimal("10.00"));
        assertThatThrownBy(() -> a.subtract(b))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("multiplies by factor with HALF_UP rounding")
    void multipliesByFactor() {
        Money money = Money.of(new BigDecimal("100.00"));
        Money result = money.multiply(new BigDecimal("0.8")); // 20% discount
        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("80.00"));
        assertThat(result.getAmount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("multiplication result has exactly 2 decimal places")
    void multiplicationPreservesScale() {
        Money money = Money.of(new BigDecimal("33.33"));
        Money result = money.multiply(new BigDecimal("0.333"));
        // 33.33 * 0.333 = 11.09889 → rounds to 11.10
        assertThat(result.getAmount().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("equality is value-based")
    void equalityIsValueBased() {
        Money a = new Money(new BigDecimal("10.50"));
        Money b = new Money(new BigDecimal("10.500000"));
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    @DisplayName("rejects currency mismatch in addition")
    void rejectsCurrencyMismatchInAddition() {
        Money pln = new Money(BigDecimal.TEN, Currency.getInstance("PLN"));
        Money eur = new Money(BigDecimal.TEN, Currency.getInstance("EUR"));
        assertThatThrownBy(() -> pln.add(eur))
            .isInstanceOf(ValidationException.class)
            .hasMessageContaining("Currency mismatch");
    }

    @Test
    @DisplayName("toString includes amount and currency code")
    void toStringIncludesAmountAndCurrency() {
        Money money = Money.of(new BigDecimal("42.50"));
        assertThat(money.toString()).contains("42.50").contains("PLN");
    }
}
