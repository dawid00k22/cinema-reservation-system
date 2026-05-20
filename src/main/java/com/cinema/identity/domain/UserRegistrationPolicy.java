package com.cinema.identity.domain;

import com.cinema.shared.domain.ConflictException;

/**
 * Domain service that enforces the email uniqueness rule during user registration.
 *
 * <p>Requirements: 1.2
 */
public class UserRegistrationPolicy {

    /**
     * Validates that the given email is not already registered.
     *
     * @param emailExists {@code true} if the email already exists in the repository
     * @throws ConflictException if the email is already in use
     */
    public void validateEmailUniqueness(boolean emailExists) {
        if (emailExists) {
            throw new ConflictException(
                "A user account with this email address already exists");
        }
    }
}
