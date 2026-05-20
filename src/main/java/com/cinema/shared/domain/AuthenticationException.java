package com.cinema.shared.domain;

/**
 * Thrown when authentication fails — invalid credentials, expired token, or invalid signature.
 * Maps to HTTP 401 Unauthorized.
 */
public class AuthenticationException extends DomainException {

    public AuthenticationException(String message) {
        super(message);
    }

    public static AuthenticationException invalidCredentials() {
        return new AuthenticationException("Invalid credentials");
    }

    public static AuthenticationException tokenExpired() {
        return new AuthenticationException("Authentication token has expired");
    }

    public static AuthenticationException tokenInvalid() {
        return new AuthenticationException("Authentication token is invalid");
    }
}
