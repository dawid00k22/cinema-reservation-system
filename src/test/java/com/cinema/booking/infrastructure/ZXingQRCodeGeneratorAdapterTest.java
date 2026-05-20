package com.cinema.booking.infrastructure;

import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ZXingQRCodeGeneratorAdapter}.
 *
 * <p>Requirements: 12.2, 12.8
 */
@DisplayName("ZXingQRCodeGeneratorAdapter")
class ZXingQRCodeGeneratorAdapterTest {

    private final ZXingQRCodeGeneratorAdapter adapter = new ZXingQRCodeGeneratorAdapter();

    @Test
    @DisplayName("generate() returns QRCode with non-null data and non-null imageBase64")
    void generate_returnsQRCodeWithNonNullFields() {
        TicketId ticketId = TicketId.generate();
        ReservationId reservationId = ReservationId.generate();

        QRCode qrCode = adapter.generate(ticketId, reservationId);

        assertThat(qrCode).isNotNull();
        assertThat(qrCode.data()).isNotNull().isNotEmpty();
        assertThat(qrCode.imageBase64()).isNotNull().isNotEmpty();
    }

    @Test
    @DisplayName("imageBase64 starts with valid PNG base64 prefix")
    void generate_imageBase64_isValidPng() {
        TicketId ticketId = TicketId.generate();
        ReservationId reservationId = ReservationId.generate();

        QRCode qrCode = adapter.generate(ticketId, reservationId);

        // Decode base64 and check PNG magic bytes: 0x89 0x50 0x4E 0x47
        byte[] imageBytes = Base64.getDecoder().decode(qrCode.imageBase64());
        assertThat(imageBytes).hasSizeGreaterThan(4);
        assertThat(imageBytes[0]).isEqualTo((byte) 0x89);
        assertThat(imageBytes[1]).isEqualTo((byte) 0x50); // 'P'
        assertThat(imageBytes[2]).isEqualTo((byte) 0x4E); // 'N'
        assertThat(imageBytes[3]).isEqualTo((byte) 0x47); // 'G'
    }
}
