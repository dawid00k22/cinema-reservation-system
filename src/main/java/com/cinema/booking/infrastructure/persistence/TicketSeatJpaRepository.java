package com.cinema.booking.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link TicketSeatJpaEntity}.
 */
public interface TicketSeatJpaRepository extends JpaRepository<TicketSeatJpaEntity, UUID> {

    List<TicketSeatJpaEntity> findByTicketId(UUID ticketId);
}
