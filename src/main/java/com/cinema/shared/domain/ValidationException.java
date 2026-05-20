package com.cinema.shared.domain;

import java.util.Collections;
import java.util.List;

/**
 * Thrown when input data fails domain validation rules.
 * Maps to HTTP 422 Unprocessable Entity.
 */
public class ValidationException extends DomainException {

    private final List<Violation> violations;

    public ValidationException(String message) {
        super(message);
        this.violations = Collections.emptyList();
    }

    public ValidationException(String message, List<Violation> violations) {
        super(message);
        this.violations = violations != null ? List.copyOf(violations) : Collections.emptyList();
    }

    public List<Violation> getViolations() {
        return violations;
    }

    /**
     * Represents a single field-level validation violation.
     */
    public record Violation(String field, String message) {}
}
