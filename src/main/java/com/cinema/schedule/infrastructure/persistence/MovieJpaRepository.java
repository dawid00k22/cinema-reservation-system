package com.cinema.schedule.infrastructure.persistence;

import com.cinema.schedule.domain.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link MovieJpaEntity}.
 */
public interface MovieJpaRepository extends JpaRepository<MovieJpaEntity, UUID> {

    List<MovieJpaEntity> findByTitleContainingIgnoreCase(String title);

    List<MovieJpaEntity> findByGenre(Genre genre);

    @Query("SELECT COUNT(s) > 0 FROM ScreeningJpaEntity s " +
           "WHERE s.movieId = :movieId AND s.status = 'SCHEDULED' AND s.startTime > :now")
    boolean existsByIdAndActiveScreeningsAfter(@Param("movieId") UUID movieId,
                                               @Param("now") Instant now);
}
