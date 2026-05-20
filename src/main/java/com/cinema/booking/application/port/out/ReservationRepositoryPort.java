package com.cinema.booking.application.port.out;

import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Output port for persisting and retrieving Reservation aggregates.
 */
public interface ReservationRepositoryPort {

    void save(Reservation reservation);

    Optional<Reservation> findById(ReservationId id);

    List<Reservation> findByUserId(UserId userId);

    List<Reservation> findExpiredPending(Instant now);

    List<Reservation> findActiveByScreeningId(ScreeningId screeningId);
}
