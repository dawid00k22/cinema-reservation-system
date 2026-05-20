package com.cinema.booking.domain;

import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root representing a confirmed ticket with QR code.
 *
 * <p>Requirements: 12.1–12.9
 */
public class Ticket {

    private final TicketId id;
    private final ReservationId reservationId;
    private final UserId userId;
    private final ScreeningId screeningId;
    private final List<TicketSeat> seats;
    private final QRCode qrCode;
    private final Instant createdAt;

    private Ticket(TicketId id, ReservationId reservationId, UserId userId,
                   ScreeningId screeningId, List<TicketSeat> seats,
                   QRCode qrCode, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.reservationId = Objects.requireNonNull(reservationId, "reservationId must not be null");
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.screeningId = Objects.requireNonNull(screeningId, "screeningId must not be null");
        this.seats = List.copyOf(Objects.requireNonNull(seats, "seats must not be null"));
        this.qrCode = Objects.requireNonNull(qrCode, "qrCode must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * Factory method creating a Ticket from a confirmed Reservation.
     * The reservation's reserved seats are mapped to TicketSeats (without row/number — those
     * come from the screening data; here we use placeholder values that the application layer
     * will populate via the ScheduleAvailabilityPort).
     */
    public static Ticket create(Reservation reservation, List<TicketSeat> ticketSeats,
                                QRCode qrCode, Instant createdAt) {
        Objects.requireNonNull(reservation, "reservation must not be null");
        Objects.requireNonNull(ticketSeats, "ticketSeats must not be null");
        Objects.requireNonNull(qrCode, "qrCode must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");

        return new Ticket(
            TicketId.generate(),
            reservation.getId(),
            reservation.getUserId(),
            reservation.getScreeningId(),
            ticketSeats,
            qrCode,
            createdAt
        );
    }

    /**
     * Reconstitutes a Ticket from persisted state.
     */
    public static Ticket reconstitute(TicketId id, ReservationId reservationId, UserId userId,
                                      ScreeningId screeningId, List<TicketSeat> seats,
                                      QRCode qrCode, Instant createdAt) {
        return new Ticket(id, reservationId, userId, screeningId, seats, qrCode, createdAt);
    }

    public TicketId getId() {
        return id;
    }

    public ReservationId getReservationId() {
        return reservationId;
    }

    public UserId getUserId() {
        return userId;
    }

    public ScreeningId getScreeningId() {
        return screeningId;
    }

    public List<TicketSeat> getSeats() {
        return seats;
    }

    public QRCode getQrCode() {
        return qrCode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
