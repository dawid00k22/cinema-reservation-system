package com.cinema.schedule.application.port.out;

import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.CinemaHallId;

import java.util.List;
import java.util.Optional;

/**
 * Output port for CinemaHall persistence operations.
 */
public interface CinemaHallRepositoryPort {

    void save(CinemaHall hall);

    Optional<CinemaHall> findById(CinemaHallId id);

    List<CinemaHall> findAll();
}
