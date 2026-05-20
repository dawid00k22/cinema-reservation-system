package com.cinema.booking.infrastructure.web;

import com.cinema.booking.application.port.in.CancelReservationUseCase;
import com.cinema.booking.application.port.in.CreateReservationUseCase;
import com.cinema.booking.application.port.in.GetReservationDetailsUseCase;
import com.cinema.booking.application.port.in.GetUserTicketsUseCase;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.SeatSelection;
import com.cinema.booking.domain.TicketId;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.infrastructure.security.CinemaUserDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for Booking Context endpoints.
 *
 * <p>Requirements: 8.1–8.8, 10.1–10.6, 12.7, 12.8, 13.1–13.4
 */
@RestController
@RequestMapping("/api/v1/booking")
public class BookingController {

    private final CreateReservationUseCase createReservationUseCase;
    private final CancelReservationUseCase cancelReservationUseCase;
    private final GetReservationDetailsUseCase getReservationDetailsUseCase;
    private final GetUserTicketsUseCase getUserTicketsUseCase;

    public BookingController(CreateReservationUseCase createReservationUseCase,
                             CancelReservationUseCase cancelReservationUseCase,
                             GetReservationDetailsUseCase getReservationDetailsUseCase,
                             GetUserTicketsUseCase getUserTicketsUseCase) {
        this.createReservationUseCase = createReservationUseCase;
        this.cancelReservationUseCase = cancelReservationUseCase;
        this.getReservationDetailsUseCase = getReservationDetailsUseCase;
        this.getUserTicketsUseCase = getUserTicketsUseCase;
    }

    // =========================================================================
    // POST /reservations
    // =========================================================================

    /**
     * POST /api/v1/booking/reservations — CUSTOMER.
     *
     * <p>Requirements: 8.1–8.8
     */
    @PostMapping("/reservations")
    public ResponseEntity<CreateReservationResponse> createReservation(
            @Valid @RequestBody CreateReservationRequest request,
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        UserId userId = userDetails.getUserId();

        List<SeatSelection> seats = request.seats().stream()
            .map(s -> new SeatSelection(
                new com.cinema.booking.domain.SeatId(s.seatId()),
                TicketType.valueOf(s.ticketType())))
            .collect(Collectors.toList());

        CreateReservationUseCase.CreateReservationResult result =
            createReservationUseCase.create(new CreateReservationUseCase.CreateReservationCommand(
                userId, new ScreeningId(request.screeningId()), seats));

        return ResponseEntity.status(HttpStatus.CREATED).body(new CreateReservationResponse(
            result.reservationId().value(),
            result.totalPrice().getAmount(),
            result.expiresAt(),
            result.paymentInitData().paymentLink()
        ));
    }

    // =========================================================================
    // GET /reservations/{id}
    // =========================================================================

    /**
     * GET /api/v1/booking/reservations/{id} — CUSTOMER (own reservation only).
     *
     * <p>Requirements: 8.7
     */
    @GetMapping("/reservations/{id}")
    public ResponseEntity<ReservationDetailsResponse> getReservation(
            @PathVariable UUID id,
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        GetReservationDetailsUseCase.ReservationDetails details =
            getReservationDetailsUseCase.getDetails(new ReservationId(id), userDetails.getUserId());

        List<ReservationDetailsResponse.SeatInfo> seats = details.seats().stream()
            .map(s -> new ReservationDetailsResponse.SeatInfo(
                s.getSeatId().value(),
                s.getTicketType().name(),
                s.getFinalPrice().getAmount()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(new ReservationDetailsResponse(
            details.reservationId().value(),
            details.screeningId().value(),
            details.status().name(),
            details.totalPrice().getAmount(),
            details.expiresAt(),
            seats
        ));
    }

    // =========================================================================
    // DELETE /reservations/{id}
    // =========================================================================

    /**
     * DELETE /api/v1/booking/reservations/{id} — CUSTOMER (own reservation only).
     *
     * <p>Requirements: 10.1–10.6
     */
    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable UUID id,
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        cancelReservationUseCase.cancel(new CancelReservationUseCase.CancelReservationCommand(
            new ReservationId(id), userDetails.getUserId()));

        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // GET /tickets
    // =========================================================================

    /**
     * GET /api/v1/booking/tickets — CUSTOMER (own tickets).
     *
     * <p>Requirements: 12.7, 13.1
     */
    @GetMapping("/tickets")
    public ResponseEntity<List<TicketDetailsResponse>> getTickets(
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        List<TicketDetailsResponse> tickets = getUserTicketsUseCase.getTickets(userDetails.getUserId())
            .stream()
            .map(t -> new TicketDetailsResponse(
                t.ticketId().value(),
                t.reservationId().value(),
                t.screeningId().value(),
                t.seats().stream()
                    .map(s -> new TicketDetailsResponse.SeatInfo(
                        s.getSeatId().value(), s.getRowLabel(), s.getSeatNumber(),
                        s.getTicketType().name(), s.getFinalPrice().getAmount()))
                    .collect(Collectors.toList()),
                t.qrCode().data(),
                t.createdAt()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(tickets);
    }

    // =========================================================================
    // GET /tickets/{id}/qr
    // =========================================================================

    /**
     * GET /api/v1/booking/tickets/{id}/qr — CUSTOMER, returns PNG image.
     *
     * <p>Requirements: 12.8, 13.3
     */
    @GetMapping(value = "/tickets/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getTicketQr(
            @PathVariable UUID id,
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        List<GetUserTicketsUseCase.TicketDetails> tickets =
            getUserTicketsUseCase.getTickets(userDetails.getUserId());

        GetUserTicketsUseCase.TicketDetails ticket = tickets.stream()
            .filter(t -> t.ticketId().value().equals(id))
            .findFirst()
            .orElseThrow(() -> NotFoundException.of("Ticket", id));

        byte[] imageBytes = Base64.getDecoder().decode(ticket.qrCode().imageBase64());
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .body(imageBytes);
    }

    // =========================================================================
    // DTOs
    // =========================================================================

    public record CreateReservationRequest(
        @NotNull UUID screeningId,
        @NotEmpty List<SeatSelectionDto> seats
    ) {}

    public record SeatSelectionDto(
        @NotNull UUID seatId,
        @NotNull String ticketType
    ) {}

    public record CreateReservationResponse(
        UUID reservationId,
        BigDecimal totalPrice,
        Instant expiresAt,
        String paymentLink
    ) {}

    public record ReservationDetailsResponse(
        UUID reservationId,
        UUID screeningId,
        String status,
        BigDecimal totalPrice,
        Instant expiresAt,
        List<SeatInfo> seats
    ) {
        public record SeatInfo(UUID seatId, String ticketType, BigDecimal finalPrice) {}
    }

    public record TicketDetailsResponse(
        UUID ticketId,
        UUID reservationId,
        UUID screeningId,
        List<SeatInfo> seats,
        String qrCodeData,
        Instant createdAt
    ) {
        public record SeatInfo(UUID seatId, String rowLabel, int seatNumber,
                               String ticketType, BigDecimal finalPrice) {}
    }
}
