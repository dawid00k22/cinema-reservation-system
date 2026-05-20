package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;

/**
 * Domain service that verifies user credentials during authentication.
 *
 * <p>Requirements: 2.1, 2.2, 2.3
 */
public class AuthenticationPolicy {

    /**
     * Verifies that the given plain-text password matches the stored hash.
     *
     * <p>Returns normally on success. Throws a generic error on failure to avoid
     * leaking information about whether the email or password was wrong (req 2.2, 2.3).
     *
     * @param password the plain-text password provided by the user
     * @param hash     the stored password hash for the account
     * @param hasher   port used to verify the password
     * @throws ValidationException if the credentials do not match
     */
    public void verifyCredentials(PlainPassword password, PasswordHash hash,
                                  PasswordHasherPort hasher) {
        if (!hasher.verify(password, hash)) {
            throw new ValidationException("Invalid credentials");
        }
    }
}
