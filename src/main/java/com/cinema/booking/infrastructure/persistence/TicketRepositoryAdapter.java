package com.cinema.booking.infrastructure.persistence;

import com.cinema.booking.application.port.out.TicketRepositoryPort;
import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.SeatId;
import com.cinema.booking.domain.Ticket;
import com.cinema.booking.domain.TicketId;
import com.cinema.booking.domain.TicketSeat;
import com.cinema.identity.domain.UserId;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.Money;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Infrastructure adapter implementing {@link TicketRepositoryPort} via Spring Data JPA.
 */
@Component
public class TicketRepositoryAdapter implements TicketRepositoryPort {

    private final TicketJpaRepository ticketJpaRepository;
    private final TicketSeatJpaRepository ticketSeatJpaRepository;

    public TicketRepositoryAdapter(TicketJpaRepository ticketJpaRepository,
                                   TicketSeatJpaRepository ticketSeatJpaRepository) {
        this.ticketJpaRepository = ticketJpaRepository;
        this.ticketSeatJpaRepository = ticketSeatJpaRepository;
    }

    @Override
    @Transactional
    public void save(Ticket ticket) {
        TicketJpaEntity entity = toEntity(ticket);
        ticketJpaRepository.save(entity);

        List<TicketSeatJpaEntity> seatEntities = ticket.getSeats().stream()
            .map(seat -> toSeatEntity(seat, ticket.getId().value()))
            .collect(Collectors.toList());
        ticketSeatJpaRepository.saveAll(seatEntities);
    }

    @Override
    public Optional<Ticket> findById(TicketId id) {
        return ticketJpaRepository.findById(id.value())
            .map(entity -> {
                List<TicketSeatJpaEntity> seats =
                    ticketSeatJpaRepository.findByTicketId(entity.getId());
                return toDomain(entity, seats);
            });
    }

    @Override
    public List<Ticket> findByUserId(UserId userId) {
        return ticketJpaRepository.findByUserId(userId.value()).stream()
            .map(entity -> {
                List<TicketSeatJpaEntity> seats =
                    ticketSeatJpaRepository.findByTicketId(entity.getId());
                return toDomain(entity, seats);
            })
            .collect(Collectors.toList());
    }

    @Override
    public Optional<Ticket> findByReservationId(ReservationId reservationId) {
        return ticketJpaRepository.findByReservationId(reservationId.value())
            .map(entity -> {
                List<TicketSeatJpaEntity> seats =
                    ticketSeatJpaRepository.findByTicketId(entity.getId());
                return toDomain(entity, seats);
            });
    }

    private TicketJpaEntity toEntity(Ticket ticket) {
        TicketJpaEntity entity = new TicketJpaEntity();
        entity.setId(ticket.getId().value());
        entity.setReservationId(ticket.getReservationId().value());
        entity.setUserId(ticket.getUserId().value());
        entity.setScreeningId(ticket.getScreeningId().value());
        entity.setQrCodeData(ticket.getQrCode().data());
        entity.setQrCodeImage(ticket.getQrCode().imageBase64());
        entity.setCreatedAt(ticket.getCreatedAt());
        return entity;
    }

    private TicketSeatJpaEntity toSeatEntity(TicketSeat seat, UUID ticketId) {
        TicketSeatJpaEntity entity = new TicketSeatJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setTicketId(ticketId);
        entity.setSeatId(seat.getSeatId().value());
        entity.setRowLabel(seat.getRowLabel());
        entity.setSeatNumber(seat.getSeatNumber());
        entity.setTicketType(seat.getTicketType().name());
        entity.setFinalPrice(seat.getFinalPrice().getAmount());
        return entity;
    }

    private Ticket toDomain(TicketJpaEntity entity, List<TicketSeatJpaEntity> seatEntities) {
        List<TicketSeat> seats = seatEntities.stream()
            .map(s -> new TicketSeat(
                new SeatId(s.getSeatId()),
                s.getRowLabel(),
                s.getSeatNumber(),
                TicketType.valueOf(s.getTicketType()),
                new Money(s.getFinalPrice())))
            .collect(Collectors.toList());

        return Ticket.reconstitute(
            new TicketId(entity.getId()),
            new ReservationId(entity.getReservationId()),
            new UserId(entity.getUserId()),
            new ScreeningId(entity.getScreeningId()),
            seats,
            new QRCode(entity.getQrCodeData(), entity.getQrCodeImage()),
            entity.getCreatedAt()
        );
    }
}
