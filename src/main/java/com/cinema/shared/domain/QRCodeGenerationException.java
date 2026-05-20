package com.cinema.shared.domain;

/**
 * Thrown when QR code generation fails due to an infrastructure error.
 * Sub-type of {@link InfrastructureException}. Maps to HTTP 500 Internal Server Error.
 */
public class QRCodeGenerationException extends InfrastructureException {

    public QRCodeGenerationException(String ticketId, Throwable cause) {
        super("Failed to generate QR code for ticket: " + ticketId, cause);
    }

    public QRCodeGenerationException(String message) {
        super(message);
    }
}
