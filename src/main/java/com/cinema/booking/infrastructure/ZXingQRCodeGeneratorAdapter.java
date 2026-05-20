package com.cinema.booking.infrastructure;

import com.cinema.booking.application.port.out.QRCodeGeneratorPort;
import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.shared.domain.InfrastructureException;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Infrastructure adapter generating QR codes using the ZXing library.
 *
 * <p>Requirements: 12.2, 12.8
 */
@Component
public class ZXingQRCodeGeneratorAdapter implements QRCodeGeneratorPort {

    private static final int QR_SIZE = 300;

    @Override
    public QRCode generate(TicketId ticketId, ReservationId reservationId) {
        String data = "ticket:" + ticketId.value() + ":reservation:" + reservationId.value();

        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(
                data, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE,
                Map.of(EncodeHintType.MARGIN, 1));

            BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", baos);
            String imageBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());

            return new QRCode(data, imageBase64);

        } catch (WriterException | IOException e) {
            throw new InfrastructureException("Failed to generate QR code: " + e.getMessage(), e);
        }
    }
}
