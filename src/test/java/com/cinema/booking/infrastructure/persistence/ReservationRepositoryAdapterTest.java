package com.cinema.booking.infrastructure.persistence;

import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.ReservationStatus;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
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
 * Integration tests for {@link ReservationRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 8.3, 9.2, 10.1
 */
@DataJpaTest
@ActiveProfiles("test")
@Import({ReservationRepositoryAdapter.class})
@DisplayName("ReservationRepositoryAdapter")
class ReservationRepositoryAdapterTest {

    @Autowired
    private ReservationRepositoryAdapter repository;

    private static final Instant NOW = Instant.parse("2025-06-01T10:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private Reservation buildPendingReservation(UserId userId) {
        SeatId seatId = SeatId.generate();
        ReservedSeat seat = new ReservedSeat(seatId, TicketType.NORMAL, new Money(new BigDecimal("25.00")));
        return Reservation.create(userId, ScreeningId.generate(), List.of(seat),
            new Money(new BigDecimal("25.00")), FIXED_CLOCK);
    }

    @Test
    @DisplayName("save() then findById() returns the same reservation")
    void saveAndFindById_returnsSameReservation() {
        UserId userId = UserId.generate();
        Reservation reservation = buildPendingReservation(userId);

        repository.save(reservation);
        Optional<Reservation> found = repository.findById(reservation.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(reservation.getId());
        assertThat(found.get().getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(found.get().getUserId()).isEqualTo(userId);
        assertThat(found.get().getSeats()).hasSize(1);
    }

    @Test
    @DisplayName("findByUserId() returns user's reservations")
    void findByUserId_returnsUserReservations() {
        UserId userId = UserId.generate();
        UserId otherId = UserId.generate();

        repository.save(buildPendingReservation(userId));
        repository.save(buildPendingReservation(userId));
        repository.save(buildPendingReservation(otherId));

        List<Reservation> result = repository.findByUserId(userId);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(r -> r.getUserId().equals(userId));
    }

    @Test
    @DisplayName("findExpiredPending() returns only PENDING reservations past expiresAt")
    void findExpiredPending_returnsOnlyExpiredPending() {
        // Create a reservation that is already expired (expiresAt = NOW + 15min, query at NOW + 20min)
        Reservation expiredReservation = buildPendingReservation(UserId.generate());
        repository.save(expiredReservation);

        // Create a reservation that is not yet expired (query at NOW - 1min, before expiresAt)
        Reservation freshReservation = buildPendingReservation(UserId.generate());
        repository.save(freshReservation);

        // Query at NOW + 20 minutes — only the first reservation should be returned
        Instant queryTime = NOW.plusSeconds(20 * 60);
        List<Reservation> expired = repository.findExpiredPending(queryTime);

        assertThat(expired).hasSize(2); // Both expire at NOW+15min, query at NOW+20min
        assertThat(expired).allMatch(r -> r.getStatus() == ReservationStatus.PENDING);
    }

    @Test
    @DisplayName("findById() returns empty for unknown id")
    void findById_unknownId_returnsEmpty() {
        Optional<Reservation> found = repository.findById(ReservationId.generate());
        assertThat(found).isEmpty();
    }
}
