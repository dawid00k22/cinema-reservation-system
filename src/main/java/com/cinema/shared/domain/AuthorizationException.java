package com.cinema.shared.domain;

/**
 * Thrown when a user attempts an action they are not authorized to perform.
 * Maps to HTTP 403 Forbidden.
 */
public class AuthorizationException extends DomainException {

    public AuthorizationException(String message) {
        super(message);
    }

    public static AuthorizationException accessDenied() {
        return new AuthorizationException("Access denied: insufficient permissions");
    }

    public static AuthorizationException resourceOwnershipViolation(String resourceType) {
        return new AuthorizationException(
            "Access denied: you do not own this " + resourceType);
    }
}
