package com.cinema.booking.application.service;

import com.cinema.booking.application.port.in.CancelReservationUseCase;
import com.cinema.booking.application.port.in.CreateReservationUseCase;
import com.cinema.booking.application.port.in.ExpireReservationsUseCase;
import com.cinema.booking.application.port.in.GetReservationDetailsUseCase;
import com.cinema.booking.application.port.out.ClockPort;
import com.cinema.booking.application.port.out.NotificationRequestPort;
import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.application.port.out.ScreeningAvailabilityPort;
import com.cinema.booking.domain.PricingPolicy;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationCancelled;
import com.cinema.booking.domain.ReservationCreated;
import com.cinema.booking.domain.ReservationExpired;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.ReservationNotCancellableException;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatAvailabilityService;
import com.cinema.booking.domain.SeatId;
import com.cinema.booking.domain.SeatSelection;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Application service implementing reservation management use cases.
 *
 * <p>Requirements: 8.1–8.8, 9.1–9.4, 10.1–10.6
 */
public class ReservationApplicationService
    implements CreateReservationUseCase, CancelReservationUseCase,
               GetReservationDetailsUseCase, ExpireReservationsUseCase {

    private final ReservationRepositoryPort reservationRepository;
    private final ScreeningAvailabilityPort screeningAvailability;
    private final PaymentRequestPort paymentRequest;
    private final NotificationRequestPort notificationRequest;
    private final ClockPort clock;
    private final ApplicationEventPublisher eventPublisher;
    private final SeatAvailabilityService seatAvailabilityService = new SeatAvailabilityService();
    private final PricingPolicy pricingPolicy = new PricingPolicy();

    public ReservationApplicationService(ReservationRepositoryPort reservationRepository,
                                         ScreeningAvailabilityPort screeningAvailability,
                                         PaymentRequestPort paymentRequest,
                                         NotificationRequestPort notificationRequest,
                                         ClockPort clock,
                                         ApplicationEventPublisher eventPublisher) {
        this.reservationRepository = reservationRepository;
        this.screeningAvailability = screeningAvailability;
        this.paymentRequest = paymentRequest;
        this.notificationRequest = notificationRequest;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public CreateReservationResult create(CreateReservationCommand command) {
        if (command.userId() == null) {
            throw new ValidationException("userId must not be null");
        }

        // Get screening data
        ScreeningAvailabilityPort.ScreeningData screeningData =
            screeningAvailability.getScreeningData(command.screeningId());

        // Check seat availability
        Set<SeatId> requestedSeatIds = command.seats().stream()
            .map(SeatSelection::seatId)
            .collect(Collectors.toSet());
        Set<SeatId> occupiedSeats = screeningAvailability.getOccupiedSeats(command.screeningId());
        Set<SeatId> conflicting = seatAvailabilityService.findOccupied(requestedSeatIds, occupiedSeats);

        if (!conflicting.isEmpty()) {
            throw new ConflictException("Seats are already occupied: " + conflicting);
        }

        // Calculate total price
        Money totalPrice = pricingPolicy.calculateTotal(
            command.seats(), screeningData.basePrice(), screeningData.discountRules());

        // Build reserved seats
        List<ReservedSeat> reservedSeats = command.seats().stream()
            .map(sel -> {
                Money seatPrice = pricingPolicy.calculateTotal(
                    List.of(sel), screeningData.basePrice(), screeningData.discountRules());
                return new ReservedSeat(sel.seatId(), sel.ticketType(), seatPrice);
            })
            .collect(Collectors.toList());

        // Create reservation
        Clock javaClock = Clock.fixed(clock.now(), ZoneOffset.UTC);
        Reservation reservation = Reservation.create(
            command.userId(), command.screeningId(), reservedSeats, totalPrice, javaClock);

        reservationRepository.save(reservation);

        // Initiate payment
        PaymentRequestPort.PaymentInitData paymentInitData =
            paymentRequest.initiatePayment(reservation.getId(), command.userId(), totalPrice);

        // Publish event
        eventPublisher.publishEvent(new ReservationCreated(
            reservation.getId(), reservation.getUserId(),
            reservation.getScreeningId(), reservation.getCreatedAt()));

        return new CreateReservationResult(
            reservation.getId(), totalPrice, reservation.getExpiresAt(), paymentInitData);
    }

    @Override
    public void cancel(CancelReservationCommand command) {
        Reservation reservation = reservationRepository.findById(command.reservationId())
            .orElseThrow(() -> NotFoundException.of("Reservation", command.reservationId().value()));

        if (!reservation.getUserId().equals(command.requestingUserId())) {
            throw AuthorizationException.resourceOwnershipViolation("Reservation");
        }

        reservation.cancel();
        reservationRepository.save(reservation);

        eventPublisher.publishEvent(new ReservationCancelled(
            reservation.getId(), reservation.getUserId(),
            reservation.getScreeningId(), clock.now()));

        notificationRequest.notifyReservationCancelled(
            reservation.getUserId(), reservation.getId());
    }

    @Override
    public ReservationDetails getDetails(ReservationId reservationId, com.cinema.identity.domain.UserId requestingUserId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> NotFoundException.of("Reservation", reservationId.value()));

        if (!reservation.getUserId().equals(requestingUserId)) {
            throw AuthorizationException.resourceOwnershipViolation("Reservation");
        }

        return new ReservationDetails(
            reservation.getId(),
            reservation.getScreeningId(),
            reservation.getStatus(),
            reservation.getTotalPrice(),
            reservation.getExpiresAt(),
            reservation.getSeats()
        );
    }

    @Override
    public void expireOverdue() {
        List<Reservation> expired = reservationRepository.findExpiredPending(clock.now());
        for (Reservation reservation : expired) {
            reservation.expire();
            reservationRepository.save(reservation);

            eventPublisher.publishEvent(new ReservationExpired(
                reservation.getId(), reservation.getUserId(),
                reservation.getScreeningId(), clock.now()));

            notificationRequest.notifyReservationExpired(
                reservation.getUserId(), reservation.getId());
        }
    }
}
