package com.cinema.booking.application.service;

import com.cinema.booking.application.port.in.ConfirmReservationPaymentUseCase;
import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.QRCodeGeneratorPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.TicketRepositoryPort;
import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationConfirmed;
import com.cinema.booking.domain.Ticket;
import com.cinema.booking.domain.TicketAvailable;
import com.cinema.booking.domain.TicketGenerated;
import com.cinema.booking.domain.TicketId;
import com.cinema.booking.domain.TicketSeat;
import com.cinema.shared.domain.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

/**
 * Application service implementing payment confirmation and ticket generation.
 *
 * <p>Requirements: 12.1–12.9
 */
public class BookingApplicationService implements ConfirmReservationPaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(BookingApplicationService.class);

    private final ReservationRepositoryPort reservationRepository;
    private final TicketRepositoryPort ticketRepository;
    private final QRCodeGeneratorPort qrCodeGenerator;
    private final NotificationRequestPort notificationRequest;
    private final ClockPort clock;
    private final ApplicationEventPublisher eventPublisher;

    public BookingApplicationService(ReservationRepositoryPort reservationRepository,
                                     TicketRepositoryPort ticketRepository,
                                     QRCodeGeneratorPort qrCodeGenerator,
                                     NotificationRequestPort notificationRequest,
                                     ClockPort clock,
                                     ApplicationEventPublisher eventPublisher) {
        this.reservationRepository = reservationRepository;
        this.ticketRepository = ticketRepository;
        this.qrCodeGenerator = qrCodeGenerator;
        this.notificationRequest = notificationRequest;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void confirm(ConfirmPaymentCommand command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
            .orElseThrow(() -> NotFoundException.of("Reservation", command.reservationId().value()));

        reservation.confirm();
        reservationRepository.save(reservation);

        eventPublisher.publishEvent(new ReservationConfirmed(
            reservation.getId(), reservation.getUserId(),
            reservation.getScreeningId(), clock.now()));

        // Generate QR code — if it fails, log and return (reservation stays CONFIRMED)
        QRCode qrCode;
        try {
            // Use a temporary TicketId for QR generation; actual ticket will get its own ID
            TicketId tempTicketId = TicketId.generate();
            qrCode = qrCodeGenerator.generate(tempTicketId, reservation.getId());
        } catch (Exception e) {
            log.error("QR code generation failed for reservation {}: {}",
                reservation.getId(), e.getMessage(), e);
            return;
        }

        // Build ticket seats from reserved seats (row/number not available here — use defaults)
        List<TicketSeat> ticketSeats = reservation.getSeats().stream()
            .map(rs -> new TicketSeat(rs.getSeatId(), "?", 0, rs.getTicketType(), rs.getFinalPrice()))
            .toList();

        Ticket ticket = Ticket.create(reservation, ticketSeats, qrCode, clock.now());
        ticketRepository.save(ticket);

        eventPublisher.publishEvent(new TicketGenerated(
            ticket.getId(), ticket.getReservationId(), ticket.getUserId(), clock.now()));

        eventPublisher.publishEvent(new TicketAvailable(
            ticket.getId(), ticket.getReservationId(), ticket.getUserId(), clock.now()));

        notificationRequest.notifyTicketReady(
            ticket.getUserId(), ticket.getId(), ticket.getReservationId());
    }
}
