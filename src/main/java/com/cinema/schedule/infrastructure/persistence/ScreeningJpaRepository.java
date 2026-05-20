package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.ScreeningStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link ScreeningJpaEntity}.
 */
public interface ScreeningJpaRepository extends JpaRepository<ScreeningJpaEntity, UUID> {

    List<ScreeningJpaEntity> findByCinemaHallIdAndStartTimeBetween(
        UUID cinemaHallId, Instant from, Instant to);

    List<ScreeningJpaEntity> findByStatusAndStartTimeAfter(
        ScreeningStatus status, Instant after);

    List<ScreeningJpaEntity> findByMovieId(UUID movieId);
}
