package com.cinema.schedule.application.service;

import com.cinema.schedule.application.port.in.AddScreeningUseCase;
import com.cinema.schedule.application.port.in.EditScreeningUseCase;
import com.cinema.schedule.application.port.in.GetScreeningDetailsUseCase;
import com.cinema.schedule.application.port.in.RemoveScreeningUseCase;
import com.cinema.schedule.application.port.out.BookingAvailabilityCheckPort;
import com.cinema.schedule.application.port.out.CinemaHallRepositoryPort;
import com.cinema.schedule.application.port.out.DiscountRuleRepositoryPort;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.domain.BasePrice;
import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.Screening;
import com.cinema.schedule.domain.ScreeningCancelled;
import com.cinema.schedule.domain.ScreeningCollisionPolicy;
import com.cinema.schedule.domain.ScreeningCreated;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningTime;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

/**
 * Application service implementing screening management use cases.
 *
 * <p>Requirements: 5.1–5.8
 */
public class ScreeningApplicationService
    implements AddScreeningUseCase, EditScreeningUseCase, RemoveScreeningUseCase, GetScreeningDetailsUseCase {

    private final ScreeningRepositoryPort screeningRepository;
    private final MovieRepositoryPort movieRepository;
    private final CinemaHallRepositoryPort cinemaHallRepository;
    private final DiscountRuleRepositoryPort discountRuleRepository;
    private final BookingAvailabilityCheckPort bookingAvailabilityCheck;
    private final ApplicationEventPublisher eventPublisher;
    private final ScreeningCollisionPolicy collisionPolicy = new ScreeningCollisionPolicy();

    public ScreeningApplicationService(ScreeningRepositoryPort screeningRepository,
                                       MovieRepositoryPort movieRepository,
                                       CinemaHallRepositoryPort cinemaHallRepository,
                                       DiscountRuleRepositoryPort discountRuleRepository,
                                       BookingAvailabilityCheckPort bookingAvailabilityCheck,
                                       ApplicationEventPublisher eventPublisher) {
        this.screeningRepository = screeningRepository;
        this.movieRepository = movieRepository;
        this.cinemaHallRepository = cinemaHallRepository;
        this.discountRuleRepository = discountRuleRepository;
        this.bookingAvailabilityCheck = bookingAvailabilityCheck;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public ScreeningId add(AddScreeningCommand command) {
        // Validate movie exists
        movieRepository.findById(command.movieId())
            .orElseThrow(() -> NotFoundException.of("Movie", command.movieId().value()));

        // Validate hall exists
        cinemaHallRepository.findById(command.cinemaHallId())
            .orElseThrow(() -> NotFoundException.of("CinemaHall", command.cinemaHallId().value()));

        // Check collision
        ScreeningTime newTime = new ScreeningTime(command.startTime(), command.endTime());
        List<ScreeningTime> existingTimes = screeningRepository
            .findByHallAndTimeRange(command.cinemaHallId(), command.startTime(), command.endTime())
            .stream()
            .filter(s -> s.getStatus() != com.cinema.schedule.domain.ScreeningStatus.CANCELLED)
            .map(Screening::getScreeningTime)
            .toList();

        if (collisionPolicy.hasCollision(newTime, existingTimes)) {
            throw new ConflictException("Screening time collides with an existing screening in the same hall");
        }

        Screening screening = Screening.create(
            command.movieId(),
            command.cinemaHallId(),
            command.startTime(),
            command.endTime(),
            command.basePrice()
        );
        screeningRepository.save(screening);

        eventPublisher.publishEvent(new ScreeningCreated(
            screening.getId(),
            screening.getMovieId(),
            screening.getCinemaHallId(),
            screening.getScreeningTime().startTime(),
            screening.getBasePrice().amount()
        ));

        return screening.getId();
    }

    @Override
    public void edit(EditScreeningCommand command) {
        Screening screening = screeningRepository.findById(command.screeningId())
            .orElseThrow(() -> NotFoundException.of("Screening", command.screeningId().value()));

        ScreeningTime newTime = new ScreeningTime(command.startTime(), command.endTime());

        // Check collision (exclude the current screening)
        List<ScreeningTime> existingTimes = screeningRepository
            .findByHallAndTimeRange(command.cinemaHallId(), command.startTime(), command.endTime())
            .stream()
            .filter(s -> !s.getId().equals(command.screeningId()))
            .filter(s -> s.getStatus() != com.cinema.schedule.domain.ScreeningStatus.CANCELLED)
            .map(Screening::getScreeningTime)
            .toList();

        if (collisionPolicy.hasCollision(newTime, existingTimes)) {
            throw new ConflictException("Screening time collides with an existing screening in the same hall");
        }

        screening.updateTime(newTime);
        screening.updateBasePrice(new BasePrice(command.basePrice()));
        screeningRepository.save(screening);
    }

    @Override
    public void remove(ScreeningId screeningId) {
        Screening screening = screeningRepository.findById(screeningId)
            .orElseThrow(() -> NotFoundException.of("Screening", screeningId.value()));

        if (bookingAvailabilityCheck.hasActiveReservationsOrTickets(screeningId)) {
            throw new ConflictException("Cannot cancel screening with active reservations or tickets");
        }

        screening.cancel();
        screeningRepository.save(screening);

        eventPublisher.publishEvent(new ScreeningCancelled(
            screeningId,
            java.time.Instant.now()
        ));
    }

    @Override
    public ScreeningDetails getDetails(ScreeningId screeningId) {
        Screening screening = screeningRepository.findById(screeningId)
            .orElseThrow(() -> NotFoundException.of("Screening", screeningId.value()));

        Movie movie = movieRepository.findById(screening.getMovieId())
            .orElseThrow(() -> NotFoundException.of("Movie", screening.getMovieId().value()));

        CinemaHall hall = cinemaHallRepository.findById(screening.getCinemaHallId())
            .orElseThrow(() -> NotFoundException.of("CinemaHall", screening.getCinemaHallId().value()));

        var discountRules = discountRuleRepository.findAll();

        return new ScreeningDetails(
            screeningId,
            movie,
            hall,
            screening.getScreeningTime(),
            screening.getBasePrice(),
            discountRules
        );
    }
}
