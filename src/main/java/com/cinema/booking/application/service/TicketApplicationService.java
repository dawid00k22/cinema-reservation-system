package com.cinema.booking.application.service;

import com.cinema.booking.application.port.in.GetUserTicketsUseCase;
import com.cinema.booking.application.port.out.TicketRepositoryPort;
import com.cinema.booking.domain.Ticket;
import com.cinema.identity.domain.UserId;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application service implementing ticket retrieval use cases.
 *
 * <p>Requirements: 12.7, 13.1
 */
public class TicketApplicationService implements GetUserTicketsUseCase {

    private final TicketRepositoryPort ticketRepository;

    public TicketApplicationService(TicketRepositoryPort ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public List<TicketDetails> getTickets(UserId userId) {
        return ticketRepository.findByUserId(userId).stream()
            .map(this::toDetails)
            .collect(Collectors.toList());
    }

    private TicketDetails toDetails(Ticket ticket) {
        return new TicketDetails(
            ticket.getId(),
            ticket.getReservationId(),
            ticket.getScreeningId(),
            ticket.getSeats(),
            ticket.getQrCode(),
            ticket.getCreatedAt()
        );
    }
}
