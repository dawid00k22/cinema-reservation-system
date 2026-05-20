package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the {@link PasswordPolicy} domain service.
 *
 * <p>Tests cover all boundary conditions and character-class requirements.
 * Written in TDD Red phase — these tests drive the implementation of {@link PasswordPolicy}.
 *
 * <p>Requirements: 1.4
 */
@DisplayName("PasswordPolicy domain service")
class PasswordPolicyTest {

    private PasswordPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new PasswordPolicy();
    }

    // -------------------------------------------------------------------------
    // Valid passwords
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("accepts password with 8 chars containing all required character classes")
    void acceptsMinimumValidPassword() {
        // 8 chars: uppercase, lowercase, digit, special char
        assertThatCode(() -> policy.validate(new PlainPassword("Abcdef1!")))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("accepts password with exactly 128 characters (maximum boundary)")
    void acceptsPasswordAtMaxBoundary() {
        // 128 chars: start with required classes, fill rest with lowercase
        String password = "Aa1!" + "a".repeat(124); // 4 + 124 = 128
        assertThatCode(() -> policy.validate(new PlainPassword(password)))
            .doesNotThrowAnyException();
    }

    // -------------------------------------------------------------------------
    // Length violations
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("rejects password with 7 characters (too short)")
    void rejectsPasswordTooShort() {
        // 7 chars but has all required classes
        assertThatThrownBy(() -> policy.validate(new PlainPassword("Abcd1!x")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("rejects password with 129 characters (too long)")
    void rejectsPasswordTooLong() {
        String password = "Aa1!" + "a".repeat(125); // 4 + 125 = 129
        assertThatThrownBy(() -> policy.validate(new PlainPassword(password)))
            .isInstanceOf(ValidationException.class);
    }

    // -------------------------------------------------------------------------
    // Missing character class violations
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("rejects password missing uppercase letter")
    void rejectsPasswordMissingUppercase() {
        // all lowercase + digit + special, no uppercase
        assertThatThrownBy(() -> policy.validate(new PlainPassword("abcdef1!")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("rejects password missing lowercase letter")
    void rejectsPasswordMissingLowercase() {
        // all uppercase + digit + special, no lowercase
        assertThatThrownBy(() -> policy.validate(new PlainPassword("ABCDEF1!")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("rejects password missing digit")
    void rejectsPasswordMissingDigit() {
        // uppercase + lowercase + special, no digit
        assertThatThrownBy(() -> policy.validate(new PlainPassword("Abcdefg!")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("rejects password missing special character")
    void rejectsPasswordMissingSpecialCharacter() {
        // uppercase + lowercase + digit, no special char
        assertThatThrownBy(() -> policy.validate(new PlainPassword("Abcdef12")))
            .isInstanceOf(ValidationException.class);
    }

    // -------------------------------------------------------------------------
    // Null input
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("rejects null password with ValidationException")
    void rejectsNullPassword() {
        assertThatThrownBy(() -> policy.validate(new PlainPassword(null)))
            .isInstanceOf(ValidationException.class);
    }
}
