package com.cinema.booking.application.port.out;

import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.Ticket;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Output port for persisting and retrieving Ticket aggregates.
 */
public interface TicketRepositoryPort {

    void save(Ticket ticket);

    Optional<Ticket> findById(TicketId id);

    List<Ticket> findByUserId(UserId userId);

    Optional<Ticket> findByReservationId(ReservationId reservationId);
}
