package com.cinema.booking.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link ReservedSeatJpaEntity}.
 */
public interface ReservedSeatJpaRepository extends JpaRepository<ReservedSeatJpaEntity, UUID> {

    List<ReservedSeatJpaEntity> findByReservationId(UUID reservationId);

    void deleteByReservationId(UUID reservationId);
}
