package com.cinema.booking.infrastructure.persistence;

import com.cinema.booking.application.port.out.ReservationRepositoryPort;
import com.cinema.booking.domain.Reservation;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.ReservationStatus;
import com.cinema.booking.domain.ReservedSeat;
import com.cinema.booking.domain.SeatId;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Infrastructure adapter implementing {@link ReservationRepositoryPort} via Spring Data JPA.
 */
@Component
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final ReservationJpaRepository reservationJpaRepository;
    private final ReservedSeatJpaRepository reservedSeatJpaRepository;

    public ReservationRepositoryAdapter(ReservationJpaRepository reservationJpaRepository,
                                        ReservedSeatJpaRepository reservedSeatJpaRepository) {
        this.reservationJpaRepository = reservationJpaRepository;
        this.reservedSeatJpaRepository = reservedSeatJpaRepository;
    }

    @Override
    @Transactional
    public void save(Reservation reservation) {
        ReservationJpaEntity entity = toEntity(reservation);
        reservationJpaRepository.save(entity);

        // Delete and re-insert seats (simple upsert strategy)
        reservedSeatJpaRepository.deleteByReservationId(reservation.getId().value());
        List<ReservedSeatJpaEntity> seatEntities = reservation.getSeats().stream()
            .map(seat -> toSeatEntity(seat, reservation.getId().value()))
            .collect(Collectors.toList());
        reservedSeatJpaRepository.saveAll(seatEntities);
    }

    @Override
    public Optional<Reservation> findById(ReservationId id) {
        return reservationJpaRepository.findById(id.value())
            .map(entity -> {
                List<ReservedSeatJpaEntity> seats =
                    reservedSeatJpaRepository.findByReservationId(entity.getId());
                return toDomain(entity, seats);
            });
    }

    @Override
    public List<Reservation> findByUserId(UserId userId) {
        return reservationJpaRepository.findByUserId(userId.value()).stream()
            .map(entity -> {
                List<ReservedSeatJpaEntity> seats =
                    reservedSeatJpaRepository.findByReservationId(entity.getId());
                return toDomain(entity, seats);
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> findExpiredPending(Instant now) {
        return reservationJpaRepository
            .findByStatusAndExpiresAtBefore(ReservationStatus.PENDING.name(), now)
            .stream()
            .map(entity -> {
                List<ReservedSeatJpaEntity> seats =
                    reservedSeatJpaRepository.findByReservationId(entity.getId());
                return toDomain(entity, seats);
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> findActiveByScreeningId(ScreeningId screeningId) {
        List<String> activeStatuses = List.of(
            ReservationStatus.PENDING.name(), ReservationStatus.CONFIRMED.name());
        return reservationJpaRepository
            .findByScreeningIdAndStatusIn(screeningId.value(), activeStatuses)
            .stream()
            .map(entity -> {
                List<ReservedSeatJpaEntity> seats =
                    reservedSeatJpaRepository.findByReservationId(entity.getId());
                return toDomain(entity, seats);
            })
            .collect(Collectors.toList());
    }

    private ReservationJpaEntity toEntity(Reservation reservation) {
        ReservationJpaEntity entity = new ReservationJpaEntity();
        entity.setId(reservation.getId().value());
        entity.setUserId(reservation.getUserId().value());
        entity.setScreeningId(reservation.getScreeningId().value());
        entity.setStatus(reservation.getStatus().name());
        entity.setTotalPrice(reservation.getTotalPrice().getAmount());
        entity.setCreatedAt(reservation.getCreatedAt());
        entity.setExpiresAt(reservation.getExpiresAt());
        entity.setUpdatedAt(Instant.now());
        return entity;
    }

    private ReservedSeatJpaEntity toSeatEntity(ReservedSeat seat, UUID reservationId) {
        ReservedSeatJpaEntity entity = new ReservedSeatJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setReservationId(reservationId);
        entity.setSeatId(seat.getSeatId().value());
        entity.setTicketType(seat.getTicketType().name());
        entity.setFinalPrice(seat.getFinalPrice().getAmount());
        return entity;
    }

    private Reservation toDomain(ReservationJpaEntity entity, List<ReservedSeatJpaEntity> seatEntities) {
        List<ReservedSeat> seats = seatEntities.stream()
            .map(s -> new ReservedSeat(
                new SeatId(s.getSeatId()),
                TicketType.valueOf(s.getTicketType()),
                new Money(s.getFinalPrice())))
            .collect(Collectors.toList());

        return Reservation.reconstitute(
            new ReservationId(entity.getId()),
            new UserId(entity.getUserId()),
            new ScreeningId(entity.getScreeningId()),
            seats,
            ReservationStatus.valueOf(entity.getStatus()),
            new Money(entity.getTotalPrice()),
            entity.getCreatedAt(),
            entity.getExpiresAt()
        );
    }
}
