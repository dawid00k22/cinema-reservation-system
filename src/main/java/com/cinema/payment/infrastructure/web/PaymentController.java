package com.cinema.payment.infrastructure.web;

import com.cinema.booking.domain.ReservationId;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.domain.UserRole;
import com.cinema.payment.application.port.in.CancelPaymentUseCase;
import com.cinema.payment.application.port.in.CreatePaymentUseCase;
import com.cinema.payment.application.port.in.GetPaymentStatusUseCase;
import com.cinema.payment.application.port.in.HandlePaymentCallbackUseCase;
import com.cinema.payment.application.port.in.RefundPaymentUseCase;
import com.cinema.payment.domain.PaymentId;
import com.cinema.payment.domain.PaymentStatus;
import com.cinema.shared.domain.Money;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * REST controller for the Payment Context.
 *
 * <p>Requirements: 11.1–11.9
 */
@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

    private final CreatePaymentUseCase createPaymentUseCase;
    private final GetPaymentStatusUseCase getPaymentStatusUseCase;
    private final CancelPaymentUseCase cancelPaymentUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final HandlePaymentCallbackUseCase handlePaymentCallbackUseCase;
    private final VerifyUserAccessUseCase verifyUserAccessUseCase;

    public PaymentController(CreatePaymentUseCase createPaymentUseCase,
                             GetPaymentStatusUseCase getPaymentStatusUseCase,
                             CancelPaymentUseCase cancelPaymentUseCase,
                             RefundPaymentUseCase refundPaymentUseCase,
                             HandlePaymentCallbackUseCase handlePaymentCallbackUseCase,
                             VerifyUserAccessUseCase verifyUserAccessUseCase) {
        this.createPaymentUseCase = createPaymentUseCase;
        this.getPaymentStatusUseCase = getPaymentStatusUseCase;
        this.cancelPaymentUseCase = cancelPaymentUseCase;
        this.refundPaymentUseCase = refundPaymentUseCase;
        this.handlePaymentCallbackUseCase = handlePaymentCallbackUseCase;
        this.verifyUserAccessUseCase = verifyUserAccessUseCase;
    }

    /**
     * POST /api/v1/payment/payments — Create a new payment (CUSTOMER).
     */
    @PostMapping("/payments")
    public ResponseEntity<CreatePaymentResponse> createPayment(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreatePaymentRequest request) {

        UserAccessData user = verifyUserAccessUseCase.verify(authHeader, UserRole.CUSTOMER);

        CreatePaymentUseCase.CreatePaymentResult result = createPaymentUseCase.create(
            new CreatePaymentUseCase.CreatePaymentCommand(
                new ReservationId(request.reservationId()),
                user.userId(),
                new Money(request.amount())
            )
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new CreatePaymentResponse(result.paymentId().value(), result.paymentLink()));
    }

    /**
     * GET /api/v1/payment/payments/{id}/status — Get payment status (CUSTOMER).
     */
    @GetMapping("/payments/{id}/status")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable UUID id) {

        verifyUserAccessUseCase.verify(authHeader, UserRole.CUSTOMER);

        PaymentStatus status = getPaymentStatusUseCase.getStatus(new PaymentId(id));
        return ResponseEntity.ok(new PaymentStatusResponse(id, status.name()));
    }

    /**
     * DELETE /api/v1/payment/payments/{id} — Cancel a payment (CUSTOMER).
     */
    @DeleteMapping("/payments/{id}")
    public ResponseEntity<Void> cancelPayment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable UUID id) {

        UserAccessData user = verifyUserAccessUseCase.verify(authHeader, UserRole.CUSTOMER);
        cancelPaymentUseCase.cancel(new PaymentId(id), user.userId());
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/v1/payment/payments/{id}/refund — Refund a payment (CUSTOMER).
     */
    @PostMapping("/payments/{id}/refund")
    public ResponseEntity<Void> refundPayment(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable UUID id) {

        UserAccessData user = verifyUserAccessUseCase.verify(authHeader, UserRole.CUSTOMER);
        refundPaymentUseCase.refund(new PaymentId(id), user.userId());
        return ResponseEntity.ok().build();
    }

    /**
     * POST /api/v1/payment/callbacks/stripe — Handle payment gateway callback (public webhook).
     */
    @PostMapping("/callbacks/stripe")
    public ResponseEntity<Void> handleCallback(@RequestBody PaymentCallbackRequest request) {
        handlePaymentCallbackUseCase.handle(
            new HandlePaymentCallbackUseCase.PaymentCallbackCommand(
                request.providerTransactionId(),
                new ReservationId(request.reservationId()),
                request.success(),
                new Money(request.amount())
            )
        );
        return ResponseEntity.ok().build();
    }

    // -------------------------------------------------------------------------
    // DTOs
    // -------------------------------------------------------------------------

    public record CreatePaymentRequest(UUID reservationId, BigDecimal amount) {}

    public record CreatePaymentResponse(UUID paymentId, String paymentLink) {}

    public record PaymentStatusResponse(UUID paymentId, String status) {}

    public record PaymentCallbackRequest(
        String providerTransactionId,
        UUID reservationId,
        boolean success,
        BigDecimal amount
    ) {}
}
