package com.cinema.shared.domain;

/**
 * Thrown when an operation conflicts with the current state of the system.
 * Maps to HTTP 409 Conflict.
 */
public class ConflictException extends DomainException {

    public ConflictException(String message) {
        super(message);
    }
}
