package com.cinema.booking.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link TicketJpaEntity}.
 */
public interface TicketJpaRepository extends JpaRepository<TicketJpaEntity, UUID> {

    List<TicketJpaEntity> findByUserId(UUID userId);

    Optional<TicketJpaEntity> findByReservationId(UUID reservationId);
}
