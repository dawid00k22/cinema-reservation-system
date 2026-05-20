package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Infrastructure adapter implementing {@link ScreeningRepositoryPort} via Spring Data JPA.
 */
@Component
public class ScreeningRepositoryAdapter implements ScreeningRepositoryPort {

    private final ScreeningJpaRepository jpaRepository;

    public ScreeningRepositoryAdapter(ScreeningJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Screening screening) {
        jpaRepository.save(ScreeningJpaEntity.toEntity(screening));
    }

    @Override
    public Optional<Screening> findById(ScreeningId id) {
        return jpaRepository.findById(id.value())
            .map(ScreeningJpaEntity::toDomain);
    }

    @Override
    public List<Screening> findByHallAndTimeRange(CinemaHallId hallId, Instant from, Instant to) {
        return jpaRepository.findByCinemaHallIdAndStartTimeBetween(hallId.value(), from, to)
            .stream()
            .map(ScreeningJpaEntity::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Screening> findActiveAfter(Instant now) {
        return jpaRepository.findByStatusAndStartTimeAfter(ScreeningStatus.SCHEDULED, now)
            .stream()
            .map(ScreeningJpaEntity::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Screening> findByMovieId(MovieId movieId) {
        return jpaRepository.findByMovieId(movieId.value())
            .stream()
            .map(ScreeningJpaEntity::toDomain)
            .collect(Collectors.toList());
    }
}
