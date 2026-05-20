package com.cinema.shared.domain;

/**
 * Thrown when an infrastructure-level failure occurs (e.g., external service unavailable).
 * Maps to HTTP 500 Internal Server Error.
 */
public class InfrastructureException extends DomainException {

    public InfrastructureException(String message) {
        super(message);
    }

    public InfrastructureException(String message, Throwable cause) {
        super(message, cause);
    }
}
