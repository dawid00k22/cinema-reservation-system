package com.cinema.booking.domain;

import java.util.Objects;

/**
 * Value object representing a QR code with its raw data and base64-encoded PNG image.
 */
public record QRCode(String data, String imageBase64) {

    public QRCode {
        Objects.requireNonNull(data, "QRCode data must not be null");
        Objects.requireNonNull(imageBase64, "QRCode imageBase64 must not be null");
    }
}
