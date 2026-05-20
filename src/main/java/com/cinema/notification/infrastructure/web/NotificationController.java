package com.cinema.notification.infrastructure.web;

import com.cinema.notification.application.port.in.GetNotificationHistoryUseCase;
import com.cinema.notification.application.port.in.MarkNotificationReadUseCase;
import com.cinema.notification.domain.NotificationId;
import com.cinema.shared.infrastructure.security.CinemaUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for the Notification Context.
 *
 * <p>Requirements: 14.1–14.4
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final GetNotificationHistoryUseCase getHistoryUseCase;
    private final MarkNotificationReadUseCase markReadUseCase;

    public NotificationController(GetNotificationHistoryUseCase getHistoryUseCase,
                                   MarkNotificationReadUseCase markReadUseCase) {
        this.getHistoryUseCase = getHistoryUseCase;
        this.markReadUseCase = markReadUseCase;
    }

    /**
     * GET /api/v1/notifications — Returns notification history for the authenticated CUSTOMER.
     *
     * <p>Requirements: 14.1
     */
    @GetMapping
    public ResponseEntity<List<NotificationSummaryResponse>> getHistory(
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        List<NotificationSummaryResponse> response = getHistoryUseCase
            .getHistory(userDetails.getUserId())
            .stream()
            .map(s -> new NotificationSummaryResponse(
                s.notificationId().value(),
                s.type().name(),
                s.subject(),
                s.status().name(),
                s.createdAt()
            ))
            .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/v1/notifications/{id}/read — Marks a notification as read (CUSTOMER, own only).
     *
     * <p>Requirements: 14.3, 14.4
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markRead(
            @PathVariable UUID id,
            @AuthenticationPrincipal CinemaUserDetails userDetails) {

        markReadUseCase.markRead(new NotificationId(id), userDetails.getUserId());
        return ResponseEntity.ok().build();
    }

    // -------------------------------------------------------------------------
    // DTOs
    // -------------------------------------------------------------------------

    public record NotificationSummaryResponse(
        UUID notificationId,
        String type,
        String subject,
        String status,
        Instant createdAt
    ) {}
}
