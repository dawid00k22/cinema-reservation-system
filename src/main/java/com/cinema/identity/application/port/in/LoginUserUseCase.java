package com.cinema.identity.application.port.in;

import com.cinema.identity.domain.AuthToken;

/**
 * Input port for authenticating a user and issuing an {@link AuthToken}.
 *
 * <p>Requirements: 2.1, 2.2, 2.3
 */
public interface LoginUserUseCase {

    /**
     * Authenticates the user and returns a signed {@link AuthToken}.
     *
     * @param command the login command containing email and password
     * @return a signed {@link AuthToken} containing UserId, UserRole, and expiry
     * @throws com.cinema.shared.domain.ValidationException if credentials are invalid
     *         (same generic message for unknown email and wrong password — req 2.2, 2.3)
     */
    AuthToken login(LoginCommand command);

    /**
     * Command carrying the credentials for authentication.
     *
     * @param email         the user's email address
     * @param plainPassword the user's plain-text password
     */
    record LoginCommand(String email, String plainPassword) {}
}
