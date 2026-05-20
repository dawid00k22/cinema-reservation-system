package com.cinema.schedule.infrastructure.web;

import com.cinema.schedule.application.port.in.AddMovieUseCase;
import com.cinema.schedule.application.port.in.AddScreeningUseCase;
import com.cinema.schedule.application.port.in.ConfigureDiscountUseCase;
import com.cinema.schedule.application.port.in.EditMovieUseCase;
import com.cinema.schedule.application.port.in.EditScreeningUseCase;
import com.cinema.schedule.application.port.in.GetScheduleUseCase;
import com.cinema.schedule.application.port.in.GetScreeningDetailsUseCase;
import com.cinema.schedule.application.port.in.RemoveMovieUseCase;
import com.cinema.schedule.application.port.in.RemoveScreeningUseCase;
import com.cinema.schedule.application.port.in.SetScreeningPriceUseCase;
import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for Schedule Management Context endpoints.
 *
 * <p>Requirements: 4.1–4.8, 5.1–5.8, 6.1–6.5, 7.1–7.7
 */
@RestController
@RequestMapping("/api/v1/schedule")
public class ScheduleController {

    private final GetScheduleUseCase getScheduleUseCase;
    private final GetScreeningDetailsUseCase getScreeningDetailsUseCase;
    private final AddMovieUseCase addMovieUseCase;
    private final EditMovieUseCase editMovieUseCase;
    private final RemoveMovieUseCase removeMovieUseCase;
    private final AddScreeningUseCase addScreeningUseCase;
    private final EditScreeningUseCase editScreeningUseCase;
    private final RemoveScreeningUseCase removeScreeningUseCase;
    private final SetScreeningPriceUseCase setScreeningPriceUseCase;
    private final ConfigureDiscountUseCase configureDiscountUseCase;

    public ScheduleController(GetScheduleUseCase getScheduleUseCase,
                               GetScreeningDetailsUseCase getScreeningDetailsUseCase,
                               AddMovieUseCase addMovieUseCase,
                               EditMovieUseCase editMovieUseCase,
                               RemoveMovieUseCase removeMovieUseCase,
                               AddScreeningUseCase addScreeningUseCase,
                               EditScreeningUseCase editScreeningUseCase,
                               RemoveScreeningUseCase removeScreeningUseCase,
                               SetScreeningPriceUseCase setScreeningPriceUseCase,
                               ConfigureDiscountUseCase configureDiscountUseCase) {
        this.getScheduleUseCase = getScheduleUseCase;
        this.getScreeningDetailsUseCase = getScreeningDetailsUseCase;
        this.addMovieUseCase = addMovieUseCase;
        this.editMovieUseCase = editMovieUseCase;
        this.removeMovieUseCase = removeMovieUseCase;
        this.addScreeningUseCase = addScreeningUseCase;
        this.editScreeningUseCase = editScreeningUseCase;
        this.removeScreeningUseCase = removeScreeningUseCase;
        this.setScreeningPriceUseCase = setScreeningPriceUseCase;
        this.configureDiscountUseCase = configureDiscountUseCase;
    }

    // =========================================================================
    // Public endpoints
    // =========================================================================

    /**
     * GET /api/v1/schedule/screenings — public, optional filters.
     *
     * <p>Requirements: 7.1–7.6
     */
    @GetMapping("/screenings")
    public ResponseEntity<List<ScreeningSummaryResponse>> getSchedule(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Genre genre) {

        GetScheduleUseCase.ScheduleFilter filter = new GetScheduleUseCase.ScheduleFilter(
            Optional.ofNullable(date),
            Optional.ofNullable(title),
            Optional.ofNullable(genre)
        );

        List<ScreeningSummaryResponse> response = getScheduleUseCase.getSchedule(filter)
            .stream()
            .map(s -> new ScreeningSummaryResponse(
                s.screeningId().value(),
                s.movieTitle(),
                s.startTime(),
                s.hallName(),
                s.basePrice()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/schedule/screenings/{id} — public.
     *
     * <p>Requirements: 5.7, 5.8, 7.7
     */
    @GetMapping("/screenings/{id}")
    public ResponseEntity<ScreeningDetailsResponse> getScreeningDetails(
            @PathVariable UUID id) {

        GetScreeningDetailsUseCase.ScreeningDetails details =
            getScreeningDetailsUseCase.getDetails(new ScreeningId(id));

        ScreeningDetailsResponse response = new ScreeningDetailsResponse(
            details.screeningId().value(),
            new ScreeningDetailsResponse.MovieInfo(
                details.movie().getId().value(),
                details.movie().getTitle().value(),
                details.movie().getDescription().value(),
                details.movie().getDuration().minutes(),
                details.movie().getGenre(),
                details.movie().getAgeCategory()
            ),
            new ScreeningDetailsResponse.HallInfo(
                details.cinemaHall().getId().value(),
                details.cinemaHall().getName(),
                details.cinemaHall().getSeats().size()
            ),
            details.screeningTime().startTime(),
            details.screeningTime().endTime(),
            details.basePrice().amount(),
            details.discountRules().stream()
                .map(r -> new ScreeningDetailsResponse.DiscountRuleInfo(
                    r.ticketType().name(),
                    r.fraction()
                ))
                .collect(Collectors.toList())
        );

        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // Admin — Movies
    // =========================================================================

    /**
     * POST /api/v1/schedule/admin/movies — ADMIN only.
     *
     * <p>Requirements: 4.1, 4.2
     */
    @PostMapping("/admin/movies")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> addMovie(
            @Valid @RequestBody AddMovieRequest request) {

        MovieId movieId = addMovieUseCase.add(new AddMovieUseCase.AddMovieCommand(
            request.title(),
            request.description(),
            request.durationMin(),
            request.genre(),
            request.ageCategory()
        ));

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("movieId", movieId.value().toString()));
    }

    /**
     * PUT /api/v1/schedule/admin/movies/{id} — ADMIN only.
     *
     * <p>Requirements: 4.3–4.5
     */
    @PutMapping("/admin/movies/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> editMovie(
            @PathVariable UUID id,
            @Valid @RequestBody EditMovieRequest request) {

        editMovieUseCase.edit(new EditMovieUseCase.EditMovieCommand(
            new MovieId(id),
            request.title(),
            request.description(),
            request.durationMin(),
            request.genre(),
            request.ageCategory()
        ));

        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/v1/schedule/admin/movies/{id} — ADMIN only.
     *
     * <p>Requirements: 4.6–4.8
     */
    @DeleteMapping("/admin/movies/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeMovie(@PathVariable UUID id) {
        removeMovieUseCase.remove(new MovieId(id));
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // Admin — Screenings
    // =========================================================================

    /**
     * POST /api/v1/schedule/admin/screenings — ADMIN only.
     *
     * <p>Requirements: 5.1, 5.2
     */
    @PostMapping("/admin/screenings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> addScreening(
            @Valid @RequestBody AddScreeningRequest request) {

        ScreeningId screeningId = addScreeningUseCase.add(new AddScreeningUseCase.AddScreeningCommand(
            new MovieId(request.movieId()),
            new CinemaHallId(request.cinemaHallId()),
            request.startTime(),
            request.endTime(),
            request.basePrice()
        ));

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("screeningId", screeningId.value().toString()));
    }

    /**
     * PUT /api/v1/schedule/admin/screenings/{id} — ADMIN only.
     *
     * <p>Requirements: 5.3
     */
    @PutMapping("/admin/screenings/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> editScreening(
            @PathVariable UUID id,
            @Valid @RequestBody EditScreeningRequest request) {

        editScreeningUseCase.edit(new EditScreeningUseCase.EditScreeningCommand(
            new ScreeningId(id),
            request.startTime(),
            request.endTime(),
            new CinemaHallId(request.cinemaHallId()),
            request.basePrice()
        ));

        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/v1/schedule/admin/screenings/{id} — ADMIN only.
     *
     * <p>Requirements: 5.4, 5.5
     */
    @DeleteMapping("/admin/screenings/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeScreening(@PathVariable UUID id) {
        removeScreeningUseCase.remove(new ScreeningId(id));
        return ResponseEntity.noContent().build();
    }

    /**
     * PUT /api/v1/schedule/admin/screenings/{id}/price — ADMIN only.
     *
     * <p>Requirements: 6.1–6.3
     */
    @PutMapping("/admin/screenings/{id}/price")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> setScreeningPrice(
            @PathVariable UUID id,
            @Valid @RequestBody SetPriceRequest request) {

        setScreeningPriceUseCase.setPrice(new ScreeningId(id), request.basePrice());
        return ResponseEntity.ok().build();
    }

    // =========================================================================
    // Admin — Discounts
    // =========================================================================

    /**
     * PUT /api/v1/schedule/admin/discounts/{ticketType} — ADMIN only.
     *
     * <p>Requirements: 6.4, 6.5
     */
    @PutMapping("/admin/discounts/{ticketType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> configureDiscount(
            @PathVariable TicketType ticketType,
            @Valid @RequestBody ConfigureDiscountRequest request) {

        configureDiscountUseCase.configure(ticketType, request.fraction());
        return ResponseEntity.ok().build();
    }
}
