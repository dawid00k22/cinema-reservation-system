package com.cinema.schedule.domain;

import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for DiscountRule value object.
 *
 * <p>Requirements: 6.4, 6.5
 */
@DisplayName("DiscountRule")
class DiscountRuleTest {

    @Test
    @DisplayName("fraction 0.0 is valid")
    void fraction_zero_isValid() {
        DiscountRule rule = new DiscountRule(TicketType.NORMAL, BigDecimal.ZERO);
        assertThat(rule.fraction()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("fraction 1.0 is valid")
    void fraction_one_isValid() {
        DiscountRule rule = new DiscountRule(TicketType.STUDENT, BigDecimal.ONE);
        assertThat(rule.fraction()).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    @DisplayName("fraction -0.01 throws ValidationException")
    void fraction_negative_throwsValidationException() {
        assertThatThrownBy(() -> new DiscountRule(TicketType.SENIOR, new BigDecimal("-0.01")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("fraction 1.01 throws ValidationException")
    void fraction_greaterThanOne_throwsValidationException() {
        assertThatThrownBy(() -> new DiscountRule(TicketType.CHILD, new BigDecimal("1.01")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("fraction 0.5 is valid and stores ticketType correctly")
    void fraction_midValue_isValid() {
        DiscountRule rule = new DiscountRule(TicketType.STUDENT, new BigDecimal("0.5"));
        assertThat(rule.ticketType()).isEqualTo(TicketType.STUDENT);
        assertThat(rule.fraction()).isEqualByComparingTo(new BigDecimal("0.5"));
    }
}
