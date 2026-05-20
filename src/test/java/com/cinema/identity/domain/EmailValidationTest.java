package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the {@link Email} value object.
 *
 * <p>Tests cover RFC 5321 validation rules and boundary conditions.
 * Written in TDD Red phase — these tests drive the implementation of {@link Email}.
 *
 * <p>Requirements: 1.3
 */
@DisplayName("Email value object validation")
class EmailValidationTest {

    // -------------------------------------------------------------------------
    // Valid emails
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("accepts a standard valid email address")
    void acceptsStandardValidEmail() {
        Email email = new Email("user@example.com");
        assertThat(email.value()).isEqualTo("user@example.com");
    }

    @Test
    @DisplayName("accepts email with plus tag and subdomain")
    void acceptsEmailWithPlusTagAndSubdomain() {
        Email email = new Email("user+tag@sub.domain.org");
        assertThat(email.value()).isEqualTo("user+tag@sub.domain.org");
    }

    // -------------------------------------------------------------------------
    // Length boundary
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("rejects email exceeding 254 characters with ValidationException")
    void rejectsEmailExceeding254Characters() {
        // local part (64) + @ + domain that pushes total over 254
        String localPart = "a".repeat(64);
        String domain = "b".repeat(185) + ".com"; // 64 + 1 + 189 = 254 → add one more char
        String tooLong = localPart + "@" + domain + "x"; // 255 chars
        assertThat(tooLong.length()).isGreaterThan(254);

        assertThatThrownBy(() -> new Email(tooLong))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("accepts email of exactly 254 characters")
    void acceptsEmailOfExactly254Characters() {
        // local(64) + @ + domain(189) = 254
        String localPart = "a".repeat(64);
        String domain = "b".repeat(185) + ".com"; // 189 chars
        String exactly254 = localPart + "@" + domain;
        assertThat(exactly254.length()).isEqualTo(254);

        Email email = new Email(exactly254);
        assertThat(email.value()).isEqualTo(exactly254);
    }

    // -------------------------------------------------------------------------
    // Structural validation
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("rejects email without @ symbol with ValidationException")
    void rejectsEmailWithoutAtSymbol() {
        assertThatThrownBy(() -> new Email("userexample.com"))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("rejects email with empty local part with ValidationException")
    void rejectsEmailWithEmptyLocalPart() {
        assertThatThrownBy(() -> new Email("@example.com"))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("rejects email with empty domain with ValidationException")
    void rejectsEmailWithEmptyDomain() {
        assertThatThrownBy(() -> new Email("user@"))
            .isInstanceOf(ValidationException.class);
    }

    // -------------------------------------------------------------------------
    // Null input
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("rejects null email with ValidationException")
    void rejectsNullEmail() {
        assertThatThrownBy(() -> new Email(null))
            .isInstanceOf(ValidationException.class);
    }

    // -------------------------------------------------------------------------
    // Value semantics
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("two Email instances with the same value are equal")
    void equalityIsValueBased() {
        Email a = new Email("user@example.com");
        Email b = new Email("user@example.com");
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }
}
