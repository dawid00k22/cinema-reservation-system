package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieId;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Infrastructure adapter implementing {@link MovieRepositoryPort} via Spring Data JPA.
 */
@Component
public class MovieRepositoryAdapter implements MovieRepositoryPort {

    private final MovieJpaRepository jpaRepository;

    public MovieRepositoryAdapter(MovieJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Movie movie) {
        jpaRepository.save(MovieJpaEntity.toEntity(movie));
    }

    @Override
    public Optional<Movie> findById(MovieId id) {
        return jpaRepository.findById(id.value())
            .map(MovieJpaEntity::toDomain);
    }

    @Override
    public List<Movie> findAll() {
        return jpaRepository.findAll().stream()
            .map(MovieJpaEntity::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Movie> findByTitleContaining(String title) {
        return jpaRepository.findByTitleContainingIgnoreCase(title).stream()
            .map(MovieJpaEntity::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Movie> findByGenre(Genre genre) {
        return jpaRepository.findByGenre(genre).stream()
            .map(MovieJpaEntity::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public boolean hasFutureActiveScreenings(MovieId movieId) {
        return jpaRepository.existsByIdAndActiveScreeningsAfter(movieId.value(), Instant.now());
    }
}
