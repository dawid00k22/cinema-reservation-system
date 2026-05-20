package com.cinema.shared.domain;

/**
 * Thrown when the payment gateway returns an error or is unavailable.
 * Sub-type of {@link InfrastructureException}. Maps to HTTP 500 Internal Server Error.
 */
public class PaymentGatewayException extends InfrastructureException {

    public PaymentGatewayException(String message) {
        super(message);
    }

    public PaymentGatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}
