package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.application.port.out.CinemaHallRepositoryPort;
import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.CinemaHallId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Infrastructure adapter implementing {@link CinemaHallRepositoryPort} via Spring Data JPA.
 */
@Component
public class CinemaHallRepositoryAdapter implements CinemaHallRepositoryPort {

    private final CinemaHallJpaRepository jpaRepository;

    public CinemaHallRepositoryAdapter(CinemaHallJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(CinemaHall hall) {
        jpaRepository.save(CinemaHallJpaEntity.toEntity(hall));
    }

    @Override
    public Optional<CinemaHall> findById(CinemaHallId id) {
        return jpaRepository.findById(id.value())
            .map(CinemaHallJpaEntity::toDomain);
    }

    @Override
    public List<CinemaHall> findAll() {
        return jpaRepository.findAll().stream()
            .map(CinemaHallJpaEntity::toDomain)
            .collect(Collectors.toList());
    }
}
