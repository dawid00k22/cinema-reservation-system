package com.cinema.booking.application.port.out;

import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;

/**
 * Output port for generating QR codes for tickets.
 */
public interface QRCodeGeneratorPort {

    QRCode generate(TicketId ticketId, ReservationId reservationId);
}
