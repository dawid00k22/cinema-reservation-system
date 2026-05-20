package com.cinema.booking.infrastructure.persistence;

import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
import com.cinema.booking.domain.Ticket;
import com.cinema.booking.domain.TicketId;
import com.cinema.booking.domain.TicketSeat;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link TicketRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 12.3, 12.7
 */
@DataJpaTest
@ActiveProfiles("test")
@Import({ReservationRepositoryAdapter.class, TicketRepositoryAdapter.class})
@DisplayName("TicketRepositoryAdapter")
class TicketRepositoryAdapterTest {

    @Autowired
    private ReservationRepositoryAdapter reservationRepository;

    @Autowired
    private TicketRepositoryAdapter ticketRepository;

    private static final Instant NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private Reservation buildAndSaveConfirmedReservation(UserId userId) {
        SeatId seatId = SeatId.generate();
        ReservedSeat seat = new ReservedSeat(seatId, TicketType.NORMAL, new Money(new BigDecimal("25.00")));
        Reservation reservation = Reservation.create(userId, ScreeningId.generate(), List.of(seat),
            new Money(new BigDecimal("25.00")), FIXED_CLOCK);
        reservation.confirm();
        reservationRepository.save(reservation);
        return reservation;
    }

    private Ticket buildTicket(Reservation reservation) {
        SeatId seatId = reservation.getSeats().get(0).getSeatId();
        TicketSeat ticketSeat = new TicketSeat(seatId, "A", 1, TicketType.NORMAL,
            new Money(new BigDecimal("25.00")));
        return Ticket.create(reservation, List.of(ticketSeat),
            new QRCode("qr-data", "base64image"), NOW);
    }

    @Test
    @DisplayName("save() then findById() returns the same ticket")
    void saveAndFindById_returnsSameTicket() {
        UserId userId = UserId.generate();
        Reservation reservation = buildAndSaveConfirmedReservation(userId);
        Ticket ticket = buildTicket(reservation);

        ticketRepository.save(ticket);
        Optional<Ticket> found = ticketRepository.findById(ticket.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(ticket.getId());
        assertThat(found.get().getUserId()).isEqualTo(userId);
        assertThat(found.get().getQrCode().data()).isEqualTo("qr-data");
        assertThat(found.get().getSeats()).hasSize(1);
    }

    @Test
    @DisplayName("findByUserId() returns user's tickets")
    void findByUserId_returnsUserTickets() {
        UserId userId = UserId.generate();
        UserId otherId = UserId.generate();

        Reservation r1 = buildAndSaveConfirmedReservation(userId);
        Reservation r2 = buildAndSaveConfirmedReservation(userId);
        Reservation r3 = buildAndSaveConfirmedReservation(otherId);

        ticketRepository.save(buildTicket(r1));
        ticketRepository.save(buildTicket(r2));
        ticketRepository.save(buildTicket(r3));

        List<Ticket> result = ticketRepository.findByUserId(userId);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(t -> t.getUserId().equals(userId));
    }

    @Test
    @DisplayName("findById() returns empty for unknown id")
    void findById_unknownId_returnsEmpty() {
        Optional<Ticket> found = ticketRepository.findById(TicketId.generate());
        assertThat(found).isEmpty();
    }
}
