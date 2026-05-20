package com.cinema.shared.domain;

/**
 * Base class for all domain exceptions in the Cinema Reservation System.
 * All domain-specific exceptions must extend this class or one of its sub-types.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
