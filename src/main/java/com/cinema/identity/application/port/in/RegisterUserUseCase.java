package com.cinema.identity.application.port.in;

import com.cinema.identity.domain.UserId;

/**
 * Input port for registering a new user account.
 *
 * <p>Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7
 */
public interface RegisterUserUseCase {

    /**
     * Registers a new user account.
     *
     * @param command the registration command containing email, password, and name
     * @return the generated {@link UserId} for the new account
     * @throws com.cinema.shared.domain.ConflictException    if the email is already in use
     * @throws com.cinema.shared.domain.ValidationException  if the email or password is invalid
     * @throws com.cinema.shared.domain.InfrastructureException if password hashing fails
     */
    UserId register(RegisterUserCommand command);

    /**
     * Command carrying the data required to register a new user.
     *
     * @param email         the user's email address (must be RFC 5321-compliant, max 254 chars)
     * @param plainPassword the user's plain-text password (must satisfy PasswordPolicy)
     * @param firstName     the user's first name (non-empty, max 100 chars)
     * @param lastName      the user's last name (non-empty, max 100 chars)
     */
    record RegisterUserCommand(String email, String plainPassword, String firstName, String lastName) {}
}
