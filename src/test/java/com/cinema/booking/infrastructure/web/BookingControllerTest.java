package com.cinema.booking.infrastructure.web;

import com.cinema.booking.application.port.in.CancelReservationUseCase;
import com.cinema.booking.application.port.in.CreateReservationUseCase;
import com.cinema.booking.application.port.in.GetReservationDetailsUseCase;
import com.cinema.booking.application.port.in.GetUserTicketsUseCase;
import com.cinema.booking.application.port.out.PaymentRequestPort;
import com.cinema.booking.domain.QRCode;
import com.cinema.booking.domain.ReservationId;
import com.cinema.booking.domain.ReservationNotCancellableException;
import com.cinema.booking.domain.ReservationStatus;
import com.cinema.booking.domain.SeatId;
import com.cinema.booking.domain.TicketId;
import com.cinema.booking.domain.TicketSeat;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.TicketType;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.Money;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.infrastructure.security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice tests for {@link BookingController}.
 *
 * <p>Requirements: 8.1–8.8, 10.1–10.6, 12.7, 12.8, 13.1–13.4
 */
@WebMvcTest(BookingController.class)
@Import(SecurityConfig.class)
@DisplayName("BookingController")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private CreateReservationUseCase createReservationUseCase;
    @MockBean private CancelReservationUseCase cancelReservationUseCase;
    @MockBean private GetReservationDetailsUseCase getReservationDetailsUseCase;
    @MockBean private GetUserTicketsUseCase getUserTicketsUseCase;
    @MockBean private VerifyUserAccessUseCase verifyUserAccessUseCase;

    private static final String CUSTOMER_TOKEN = "Bearer customer.jwt.token";
    private static final UserId CUSTOMER_ID = UserId.generate();

    private void mockCustomerAuth() {
        when(verifyUserAccessUseCase.verify(anyString(), any()))
            .thenReturn(new UserAccessData(CUSTOMER_ID, UserRole.CUSTOMER));
    }

    // =========================================================================
    // POST /reservations
    // =========================================================================

    @Test
    @DisplayName("POST /reservations returns 201 with CUSTOMER token")
    void createReservation_withCustomerToken_returns201() throws Exception {
        mockCustomerAuth();
        ReservationId reservationId = ReservationId.generate();
        when(createReservationUseCase.create(any()))
            .thenReturn(new CreateReservationUseCase.CreateReservationResult(
                reservationId,
                new Money(new BigDecimal("25.00")),
                Instant.parse("2025-06-01T10:15:00Z"),
                new PaymentRequestPort.PaymentInitData("http://pay.example.com", "txn-1")
            ));

        String body = String.format("""
            {"screeningId":"%s","seats":[{"seatId":"%s","ticketType":"NORMAL"}]}
            """, UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/api/v1/booking/reservations")
                .header("Authorization", CUSTOMER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.reservationId").value(reservationId.value().toString()))
            .andExpect(jsonPath("$.paymentLink").value("http://pay.example.com"));
    }

    @Test
    @DisplayName("POST /reservations returns 401 without token")
    void createReservation_withoutToken_returns401() throws Exception {
        String body = String.format("""
            {"screeningId":"%s","seats":[{"seatId":"%s","ticketType":"NORMAL"}]}
            """, UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/api/v1/booking/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /reservations returns 409 on occupied seat")
    void createReservation_occupiedSeat_returns409() throws Exception {
        mockCustomerAuth();
        when(createReservationUseCase.create(any()))
            .thenThrow(new ConflictException("Seats are already occupied"));

        String body = String.format("""
            {"screeningId":"%s","seats":[{"seatId":"%s","ticketType":"NORMAL"}]}
            """, UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/api/v1/booking/reservations")
                .header("Authorization", CUSTOMER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict());
    }

    // =========================================================================
    // GET /reservations/{id}
    // =========================================================================

    @Test
    @DisplayName("GET /reservations/{id} returns 200 for own reservation")
    void getReservation_ownReservation_returns200() throws Exception {
        mockCustomerAuth();
        ReservationId reservationId = ReservationId.generate();
        when(getReservationDetailsUseCase.getDetails(any(), any()))
            .thenReturn(new GetReservationDetailsUseCase.ReservationDetails(
                reservationId,
                ScreeningId.generate(),
                ReservationStatus.PENDING,
                new Money(new BigDecimal("25.00")),
                Instant.parse("2025-06-01T10:15:00Z"),
                List.of()
            ));

        mockMvc.perform(get("/api/v1/booking/reservations/" + reservationId.value())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("GET /reservations/{id} returns 403 for wrong owner")
    void getReservation_wrongOwner_returns403() throws Exception {
        mockCustomerAuth();
        when(getReservationDetailsUseCase.getDetails(any(), any()))
            .thenThrow(AuthorizationException.resourceOwnershipViolation("Reservation"));

        mockMvc.perform(get("/api/v1/booking/reservations/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /reservations/{id} returns 404 for unknown id")
    void getReservation_unknownId_returns404() throws Exception {
        mockCustomerAuth();
        when(getReservationDetailsUseCase.getDetails(any(), any()))
            .thenThrow(NotFoundException.of("Reservation", UUID.randomUUID()));

        mockMvc.perform(get("/api/v1/booking/reservations/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isNotFound());
    }

    // =========================================================================
    // DELETE /reservations/{id}
    // =========================================================================

    @Test
    @DisplayName("DELETE /reservations/{id} returns 204 on PENDING reservation")
    void cancelReservation_pending_returns204() throws Exception {
        mockCustomerAuth();
        doNothing().when(cancelReservationUseCase).cancel(any());

        mockMvc.perform(delete("/api/v1/booking/reservations/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /reservations/{id} returns 409 on CONFIRMED reservation")
    void cancelReservation_confirmed_returns409() throws Exception {
        mockCustomerAuth();
        doThrow(ReservationNotCancellableException.forStatus(ReservationStatus.CONFIRMED))
            .when(cancelReservationUseCase).cancel(any());

        mockMvc.perform(delete("/api/v1/booking/reservations/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("DELETE /reservations/{id} returns 403 for wrong owner")
    void cancelReservation_wrongOwner_returns403() throws Exception {
        mockCustomerAuth();
        doThrow(AuthorizationException.resourceOwnershipViolation("Reservation"))
            .when(cancelReservationUseCase).cancel(any());

        mockMvc.perform(delete("/api/v1/booking/reservations/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isForbidden());
    }

    // =========================================================================
    // GET /tickets
    // =========================================================================

    @Test
    @DisplayName("GET /tickets returns 200 with list")
    void getTickets_returns200WithList() throws Exception {
        mockCustomerAuth();
        TicketId ticketId = TicketId.generate();
        ReservationId reservationId = ReservationId.generate();
        ScreeningId screeningId = ScreeningId.generate();
        SeatId seatId = SeatId.generate();

        TicketSeat ticketSeat = new TicketSeat(seatId, "A", 1, TicketType.NORMAL,
            new Money(new BigDecimal("25.00")));

        when(getUserTicketsUseCase.getTickets(any()))
            .thenReturn(List.of(new GetUserTicketsUseCase.TicketDetails(
                ticketId, reservationId, screeningId,
                List.of(ticketSeat),
                new QRCode("qr-data", "base64image"),
                Instant.parse("2025-06-01T10:00:00Z")
            )));

        mockMvc.perform(get("/api/v1/booking/tickets")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].ticketId").value(ticketId.value().toString()))
            .andExpect(jsonPath("$[0].qrCodeData").value("qr-data"));
    }

    // =========================================================================
    // GET /tickets/{id}/qr
    // =========================================================================

    @Test
    @DisplayName("GET /tickets/{id}/qr returns 200 with image/png content type")
    void getTicketQr_returns200WithPngContentType() throws Exception {
        mockCustomerAuth();
        TicketId ticketId = TicketId.generate();
        ReservationId reservationId = ReservationId.generate();
        ScreeningId screeningId = ScreeningId.generate();
        SeatId seatId = SeatId.generate();

        // Create a minimal valid PNG (1x1 pixel)
        byte[] pngBytes = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");
        String base64Png = Base64.getEncoder().encodeToString(pngBytes);

        TicketSeat ticketSeat = new TicketSeat(seatId, "A", 1, TicketType.NORMAL,
            new Money(new BigDecimal("25.00")));

        when(getUserTicketsUseCase.getTickets(any()))
            .thenReturn(List.of(new GetUserTicketsUseCase.TicketDetails(
                ticketId, reservationId, screeningId,
                List.of(ticketSeat),
                new QRCode("qr-data", base64Png),
                Instant.parse("2025-06-01T10:00:00Z")
            )));

        mockMvc.perform(get("/api/v1/booking/tickets/" + ticketId.value() + "/qr")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("GET /tickets/{id}/qr returns 404 for unknown ticket")
    void getTicketQr_unknownTicket_returns404() throws Exception {
        mockCustomerAuth();
        when(getUserTicketsUseCase.getTickets(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/booking/tickets/" + UUID.randomUUID() + "/qr")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isNotFound());
    }
}
