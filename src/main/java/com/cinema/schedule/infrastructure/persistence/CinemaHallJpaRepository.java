package com.cinema.schedule.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA repository for {@link CinemaHallJpaEntity}.
 */
public interface CinemaHallJpaRepository extends JpaRepository<CinemaHallJpaEntity, UUID> {
}
