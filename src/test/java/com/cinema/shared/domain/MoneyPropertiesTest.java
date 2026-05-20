package com.cinema.shared.domain;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.Scale;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-based tests for the {@link Money} value object.
 *
 * <p><b>Validates: Requirements 6.6</b> — PricingPolicy calculation is exact;
 * Money stores exactly 2 decimal places for any valid BigDecimal input.
 *
 * <p>Property 14 (partial): Money arithmetic preserves scale.
 * Verifies that {@code Money} constructed from any valid {@code BigDecimal}
 * always stores exactly 2 decimal places (HALF_UP rounding).
 *
 * <p>Feature: cinema-reservation-system, Property 14
 */
class MoneyPropertiesTest {

    // -------------------------------------------------------------------------
    // Property 14 (partial): Money always stores exactly 2 decimal places
    // -------------------------------------------------------------------------

    /**
     * For any non-negative BigDecimal with up to 10 decimal places,
     * Money must store the value rounded to exactly 2 decimal places.
     *
     * <p><b>Validates: Requirements 6.6</b>
     */
    @Property(tries = 500)
    void moneyAlwaysStoresExactlyTwoDecimalPlaces(
            @ForAll @BigRange(min = "0.00", max = "999999999.99") @Scale(10) BigDecimal amount) {

        Money money = new Money(amount);

        assertThat(money.getAmount().scale())
            .as("Money amount must have scale of exactly 2, but was %d for input %s",
                money.getAmount().scale(), amount)
            .isEqualTo(2);
    }

    /**
     * The stored amount must equal the input rounded to 2 decimal places with HALF_UP.
     *
     * <p><b>Validates: Requirements 6.6</b>
     */
    @Property(tries = 500)
    void moneyAmountEqualsInputRoundedHalfUp(
            @ForAll @BigRange(min = "0.00", max = "999999999.99") @Scale(10) BigDecimal amount) {

        Money money = new Money(amount);

        BigDecimal expected = amount.setScale(2, RoundingMode.HALF_UP);
        assertThat(money.getAmount())
            .as("Money amount must equal input rounded HALF_UP to 2 decimal places")
            .isEqualByComparingTo(expected);
    }

    /**
     * Money addition preserves the 2-decimal-place invariant.
     *
     * <p><b>Validates: Requirements 6.6</b>
     */
    @Property(tries = 300)
    void moneyAdditionPreservesScale(
            @ForAll @BigRange(min = "0.00", max = "499999999.99") @Scale(10) BigDecimal a,
            @ForAll @BigRange(min = "0.00", max = "499999999.99") @Scale(10) BigDecimal b) {

        Money moneyA = new Money(a);
        Money moneyB = new Money(b);

        Money result = moneyA.add(moneyB);

        assertThat(result.getAmount().scale())
            .as("Money addition result must have scale of exactly 2")
            .isEqualTo(2);
    }

    /**
     * Money multiplication preserves the 2-decimal-place invariant.
     *
     * <p><b>Validates: Requirements 6.6</b>
     */
    @Property(tries = 300)
    void moneyMultiplicationPreservesScale(
            @ForAll @BigRange(min = "0.01", max = "9999.99") @Scale(5) BigDecimal amount,
            @ForAll @BigRange(min = "0.00", max = "1.00") @Scale(5) BigDecimal factor) {

        Money money = new Money(amount);

        Money result = money.multiply(factor);

        assertThat(result.getAmount().scale())
            .as("Money multiplication result must have scale of exactly 2")
            .isEqualTo(2);
    }

    /**
     * Money constructed from a BigDecimal with zero decimal places still has scale 2.
     *
     * <p><b>Validates: Requirements 6.6</b>
     */
    @Property(tries = 200)
    void moneyFromIntegerValuedBigDecimalHasScaleTwo(
            @ForAll @BigRange(min = "0", max = "999999999") BigDecimal amount) {

        BigDecimal integerAmount = amount.setScale(0, RoundingMode.DOWN);
        Money money = new Money(integerAmount);

        assertThat(money.getAmount().scale())
            .as("Money from integer-valued BigDecimal must have scale 2")
            .isEqualTo(2);
    }

    /**
     * Negative amounts must always be rejected.
     *
     * <p><b>Validates: Requirements 6.3</b> — price must be positive
     */
    @Property(tries = 200)
    void moneyRejectsNegativeAmounts(
            @ForAll @BigRange(min = "0.01", max = "999999999.99") @Scale(5) BigDecimal positiveAmount) {

        BigDecimal negativeAmount = positiveAmount.negate();

        assertThatThrownBy(() -> new Money(negativeAmount))
            .as("Money must reject negative amount: %s", negativeAmount)
            .isInstanceOf(ValidationException.class);
    }

    /**
     * Money equality is based on value comparison (not reference), and two Money objects
     * with the same rounded value must be equal regardless of original scale.
     *
     * <p><b>Validates: Requirements 6.6</b>
     */
    @Property(tries = 200)
    void moneyEqualityIsValueBased(
            @ForAll @BigRange(min = "0.00", max = "9999.99") @Scale(2) BigDecimal amount) {

        BigDecimal withExtraScale = amount.setScale(8, RoundingMode.HALF_UP);
        Money money1 = new Money(amount);
        Money money2 = new Money(withExtraScale);

        assertThat(money1)
            .as("Money objects with same rounded value must be equal")
            .isEqualTo(money2);
    }
}
