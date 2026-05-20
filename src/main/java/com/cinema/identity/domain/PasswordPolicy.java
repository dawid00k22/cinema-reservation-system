package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;

/**
 * Domain service that validates a {@link PlainPassword} against the system's password policy.
 *
 * <p>Policy rules:
 * <ul>
 *   <li>Minimum 8 characters</li>
 *   <li>Maximum 128 characters</li>
 *   <li>At least one uppercase letter (A–Z)</li>
 *   <li>At least one lowercase letter (a–z)</li>
 *   <li>At least one digit (0–9)</li>
 *   <li>At least one special character (non-alphanumeric)</li>
 * </ul>
 *
 * <p>Requirements: 1.4, 3.3, 3.5
 */
public class PasswordPolicy {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;

    /**
     * Validates the given {@link PlainPassword} against the policy.
     *
     * @param password the plain-text password to validate (must not be null)
     * @throws ValidationException if the password violates any policy rule
     */
    public void validate(PlainPassword password) {
        // PlainPassword constructor already rejects null — but guard defensively
        if (password == null) {
            throw new ValidationException("Password must not be null");
        }

        String value = password.value();

        if (value.length() < MIN_LENGTH) {
            throw new ValidationException(
                "Password must be at least " + MIN_LENGTH + " characters long, got: " + value.length());
        }
        if (value.length() > MAX_LENGTH) {
            throw new ValidationException(
                "Password must not exceed " + MAX_LENGTH + " characters, got: " + value.length());
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : value.toCharArray()) {
            if (Character.isUpperCase(c)) hasUppercase = true;
            else if (Character.isLowerCase(c)) hasLowercase = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }

        if (!hasUppercase) {
            throw new ValidationException(
                "Password must contain at least one uppercase letter (A–Z)");
        }
        if (!hasLowercase) {
            throw new ValidationException(
                "Password must contain at least one lowercase letter (a–z)");
        }
        if (!hasDigit) {
            throw new ValidationException(
                "Password must contain at least one digit (0–9)");
        }
        if (!hasSpecial) {
            throw new ValidationException(
                "Password must contain at least one special character");
        }
    }
}
