package com.cinema.shared.domain;

/**
 * Thrown when a requested resource cannot be found.
 * Maps to HTTP 404 Not Found.
 */
public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String resourceType, Object id) {
        return new NotFoundException(resourceType + " not found with id: " + id);
    }
}
