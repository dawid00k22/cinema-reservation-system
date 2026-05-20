package com.cinema.booking.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link ReservationJpaEntity}.
 */
public interface ReservationJpaRepository extends JpaRepository<ReservationJpaEntity, UUID> {

    List<ReservationJpaEntity> findByUserId(UUID userId);

    List<ReservationJpaEntity> findByStatusAndExpiresAtBefore(String status, Instant now);

    List<ReservationJpaEntity> findByScreeningIdAndStatusIn(UUID screeningId, List<String> statuses);
}
