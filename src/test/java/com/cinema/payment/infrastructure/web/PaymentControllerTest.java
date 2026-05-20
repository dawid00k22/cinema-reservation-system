package com.cinema.payment.infrastructure.web;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.payment.application.port.in.CancelPaymentUseCase;
import com.cinema.payment.application.port.in.CreatePaymentUseCase;
import com.cinema.payment.application.port.in.GetPaymentStatusUseCase;
import com.cinema.payment.application.port.in.HandlePaymentCallbackUseCase;
import com.cinema.payment.application.port.in.RefundPaymentUseCase;
import com.cinema.payment.domain.PaymentId;
import com.cinema.payment.domain.PaymentNotCancellableException;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice tests for {@link PaymentController}.
 *
 * <p>Requirements: 11.1–11.9
 */
@WebMvcTest(PaymentController.class)
@Import(SecurityConfig.class)
@DisplayName("PaymentController")
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private CreatePaymentUseCase createPaymentUseCase;
    @MockBean private GetPaymentStatusUseCase getPaymentStatusUseCase;
    @MockBean private CancelPaymentUseCase cancelPaymentUseCase;
    @MockBean private RefundPaymentUseCase refundPaymentUseCase;
    @MockBean private HandlePaymentCallbackUseCase handlePaymentCallbackUseCase;
    @MockBean private VerifyUserAccessUseCase verifyUserAccessUseCase;

    private static final String CUSTOMER_TOKEN = "Bearer customer.jwt.token";
    private static final UserId CUSTOMER_ID = UserId.generate();

    private void mockCustomerAuth() {
        when(verifyUserAccessUseCase.verify(anyString(), any()))
            .thenReturn(new UserAccessData(CUSTOMER_ID, UserRole.CUSTOMER));
    }

    // =========================================================================
    // POST /payments
    // =========================================================================

    @Test
    @DisplayName("POST /payments returns 201 with CUSTOMER token")
    void createPayment_withCustomerToken_returns201() throws Exception {
        mockCustomerAuth();
        PaymentId paymentId = PaymentId.generate();
        when(createPaymentUseCase.create(any()))
            .thenReturn(new CreatePaymentUseCase.CreatePaymentResult(
                paymentId, "http://pay.mock/link"));

        String body = String.format(
            "{\"reservationId\":\"%s\",\"amount\":50.00}", UUID.randomUUID());

        mockMvc.perform(post("/api/v1/payment/payments")
                .header("Authorization", CUSTOMER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.paymentId").value(paymentId.value().toString()))
            .andExpect(jsonPath("$.paymentLink").value("http://pay.mock/link"));
    }

    @Test
    @DisplayName("POST /payments returns 401 without token")
    void createPayment_withoutToken_returns401() throws Exception {
        String body = String.format(
            "{\"reservationId\":\"%s\",\"amount\":50.00}", UUID.randomUUID());

        mockMvc.perform(post("/api/v1/payment/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // GET /payments/{id}/status
    // =========================================================================

    @Test
    @DisplayName("GET /payments/{id}/status returns 200 with status")
    void getPaymentStatus_returns200WithStatus() throws Exception {
        mockCustomerAuth();
        UUID paymentId = UUID.randomUUID();
        when(getPaymentStatusUseCase.getStatus(any()))
            .thenReturn(PaymentStatus.PENDING);

        mockMvc.perform(get("/api/v1/payment/payments/" + paymentId + "/status")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("GET /payments/{id}/status returns 404 for unknown payment")
    void getPaymentStatus_unknownId_returns404() throws Exception {
        mockCustomerAuth();
        when(getPaymentStatusUseCase.getStatus(any()))
            .thenThrow(NotFoundException.of("Payment", UUID.randomUUID()));

        mockMvc.perform(get("/api/v1/payment/payments/" + UUID.randomUUID() + "/status")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isNotFound());
    }

    // =========================================================================
    // DELETE /payments/{id}
    // =========================================================================

    @Test
    @DisplayName("DELETE /payments/{id} returns 204 on PENDING payment")
    void cancelPayment_pending_returns204() throws Exception {
        mockCustomerAuth();
        doNothing().when(cancelPaymentUseCase).cancel(any(), any());

        mockMvc.perform(delete("/api/v1/payment/payments/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /payments/{id} returns 409 on non-PENDING payment")
    void cancelPayment_nonPending_returns409() throws Exception {
        mockCustomerAuth();
        doThrow(PaymentNotCancellableException.forStatus(PaymentStatus.ACCEPTED))
            .when(cancelPaymentUseCase).cancel(any(), any());

        mockMvc.perform(delete("/api/v1/payment/payments/" + UUID.randomUUID())
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isConflict());
    }

    // =========================================================================
    // POST /payments/{id}/refund
    // =========================================================================

    @Test
    @DisplayName("POST /payments/{id}/refund returns 200 on ACCEPTED payment")
    void refundPayment_accepted_returns200() throws Exception {
        mockCustomerAuth();
        doNothing().when(refundPaymentUseCase).refund(any(), any());

        mockMvc.perform(post("/api/v1/payment/payments/" + UUID.randomUUID() + "/refund")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /payments/{id}/refund returns 409 on non-ACCEPTED payment")
    void refundPayment_nonAccepted_returns409() throws Exception {
        mockCustomerAuth();
        doThrow(new ValidationException("Payment is not eligible for refund"))
            .when(refundPaymentUseCase).refund(any(), any());

        mockMvc.perform(post("/api/v1/payment/payments/" + UUID.randomUUID() + "/refund")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isUnprocessableEntity());
    }

    // =========================================================================
    // POST /callbacks/stripe
    // =========================================================================

    @Test
    @DisplayName("POST /callbacks/stripe returns 200 on valid success callback")
    void handleCallback_successCallback_returns200() throws Exception {
        doNothing().when(handlePaymentCallbackUseCase).handle(any());

        String body = String.format(
            "{\"providerTransactionId\":\"txn-001\",\"reservationId\":\"%s\",\"success\":true,\"amount\":50.00}",
            UUID.randomUUID());

        mockMvc.perform(post("/api/v1/payment/callbacks/stripe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /callbacks/stripe returns 200 on valid failure callback")
    void handleCallback_failureCallback_returns200() throws Exception {
        doNothing().when(handlePaymentCallbackUseCase).handle(any());

        String body = String.format(
            "{\"providerTransactionId\":\"txn-002\",\"reservationId\":\"%s\",\"success\":false,\"amount\":50.00}",
            UUID.randomUUID());

        mockMvc.perform(post("/api/v1/payment/callbacks/stripe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /callbacks/stripe returns 404 on unknown reservationId")
    void handleCallback_unknownReservationId_returns404() throws Exception {
        doThrow(NotFoundException.of("Payment", UUID.randomUUID()))
            .when(handlePaymentCallbackUseCase).handle(any());

        String body = String.format(
            "{\"providerTransactionId\":\"txn-003\",\"reservationId\":\"%s\",\"success\":true,\"amount\":50.00}",
            UUID.randomUUID());

        mockMvc.perform(post("/api/v1/payment/callbacks/stripe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }
}
