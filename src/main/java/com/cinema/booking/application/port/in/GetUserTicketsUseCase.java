package com.cinema.booking.application.port.in;

import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.TicketId;
import com.cinema.booking.domain.TicketSeat;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;
import java.util.List;

/**
 * Input port for retrieving a user's tickets.
 *
 * <p>Requirements: 12.7, 13.1
 */
public interface GetUserTicketsUseCase {

    List<TicketDetails> getTickets(UserId userId);

    record TicketDetails(
        TicketId ticketId,
        ReservationId reservationId,
        ScreeningId screeningId,
        List<TicketSeat> seats,
        QRCode qrCode,
        Instant createdAt
    ) {}
}
