package com.cinema.schedule.infrastructure.config;

import com.cinema.schedule.application.port.out.BookingAvailabilityCheckPort;
import com.cinema.schedule.application.port.out.CinemaHallRepositoryPort;
import com.cinema.schedule.application.port.out.ClockPort;
import com.cinema.schedule.application.port.out.DiscountRuleRepositoryPort;
import com.cinema.schedule.application.port.out.MovieRepositoryPort;
import com.cinema.schedule.application.port.out.ScreeningRepositoryPort;
import com.cinema.schedule.application.service.MovieApplicationService;
import com.cinema.schedule.application.service.PricingApplicationService;
import com.cinema.schedule.application.service.ScheduleApplicationService;
import com.cinema.schedule.application.service.ScreeningApplicationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for the Schedule Management Context.
 *
 * <p>Wires all application services with their port dependencies.
 *
 * <p>Requirements: 4.1–4.8, 5.1–5.8, 6.1–6.5, 7.1–7.7
 */
@Configuration
public class ScheduleConfig {

    @Bean
    public MovieApplicationService movieApplicationService(MovieRepositoryPort movieRepository) {
        return new MovieApplicationService(movieRepository);
    }

    @Bean
    public ScreeningApplicationService screeningApplicationService(
            ScreeningRepositoryPort screeningRepository,
            MovieRepositoryPort movieRepository,
            CinemaHallRepositoryPort cinemaHallRepository,
            DiscountRuleRepositoryPort discountRuleRepository,
            BookingAvailabilityCheckPort bookingAvailabilityCheck,
            ApplicationEventPublisher eventPublisher) {
        return new ScreeningApplicationService(
            screeningRepository, movieRepository, cinemaHallRepository,
            discountRuleRepository, bookingAvailabilityCheck, eventPublisher);
    }

    @Bean
    public ScheduleApplicationService scheduleApplicationService(
            ScreeningRepositoryPort screeningRepository,
            MovieRepositoryPort movieRepository,
            CinemaHallRepositoryPort cinemaHallRepository,
            ClockPort clockPort) {
        return new ScheduleApplicationService(
            screeningRepository, movieRepository, cinemaHallRepository, clockPort);
    }

    @Bean
    public PricingApplicationService pricingApplicationService(
            ScreeningRepositoryPort screeningRepository,
            DiscountRuleRepositoryPort discountRuleRepository) {
        return new PricingApplicationService(screeningRepository, discountRuleRepository);
    }
}
