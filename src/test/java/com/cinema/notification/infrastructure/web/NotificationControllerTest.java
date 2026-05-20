package com.cinema.notification.infrastructure.web;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.notification.application.port.in.GetNotificationHistoryUseCase;
import com.cinema.notification.application.port.in.GetNotificationHistoryUseCase.NotificationSummary;
import com.cinema.notification.application.port.in.MarkNotificationReadUseCase;
import com.cinema.notification.domain.NotificationId;
import com.cinema.notification.domain.NotificationStatus;
import com.cinema.notification.domain.NotificationType;
import com.cinema.shared.domain.AuthorizationException;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice tests for {@link NotificationController}.
 *
 * <p>Requirements: 14.1–14.4
 */
@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
@DisplayName("NotificationController")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private GetNotificationHistoryUseCase getHistoryUseCase;
    @MockBean private MarkNotificationReadUseCase markReadUseCase;
    @MockBean private VerifyUserAccessUseCase verifyUserAccessUseCase;

    private static final String CUSTOMER_TOKEN = "Bearer customer.jwt.token";
    private static final UserId CUSTOMER_ID = UserId.generate();

    private void mockCustomerAuth() {
        when(verifyUserAccessUseCase.verify(anyString(), any()))
            .thenReturn(new UserAccessData(CUSTOMER_ID, UserRole.CUSTOMER));
    }

    // =========================================================================
    // GET /api/v1/notifications
    // =========================================================================

    @Test
    @DisplayName("GET / returns 200 with notification list when authenticated")
    void getHistory_authenticated_returns200WithList() throws Exception {
        mockCustomerAuth();

        NotificationId notifId = NotificationId.generate();
        Instant now = Instant.now();
        List<NotificationSummary> summaries = List.of(
            new NotificationSummary(
                notifId,
                NotificationType.WELCOME,
                "Welcome to Cinema!",
                NotificationStatus.UNREAD,
                now
            )
        );
        when(getHistoryUseCase.getHistory(any())).thenReturn(summaries);

        mockMvc.perform(get("/api/v1/notifications")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].notificationId").value(notifId.value().toString()))
            .andExpect(jsonPath("$[0].type").value("WELCOME"))
            .andExpect(jsonPath("$[0].subject").value("Welcome to Cinema!"))
            .andExpect(jsonPath("$[0].status").value("UNREAD"));
    }

    @Test
    @DisplayName("GET / returns 401 without token")
    void getHistory_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/notifications"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET / returns 200 with empty list when user has no notifications")
    void getHistory_noNotifications_returns200WithEmptyList() throws Exception {
        mockCustomerAuth();
        when(getHistoryUseCase.getHistory(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/notifications")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());
    }

    // =========================================================================
    // PUT /api/v1/notifications/{id}/read
    // =========================================================================

    @Test
    @DisplayName("PUT /{id}/read returns 200 on own notification")
    void markRead_ownNotification_returns200() throws Exception {
        mockCustomerAuth();
        doNothing().when(markReadUseCase).markRead(any(), any());

        mockMvc.perform(put("/api/v1/notifications/" + UUID.randomUUID() + "/read")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /{id}/read returns 403 when notification belongs to another user")
    void markRead_wrongOwner_returns403() throws Exception {
        mockCustomerAuth();
        doThrow(AuthorizationException.resourceOwnershipViolation("notification"))
            .when(markReadUseCase).markRead(any(), any());

        mockMvc.perform(put("/api/v1/notifications/" + UUID.randomUUID() + "/read")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /{id}/read returns 404 for unknown notification")
    void markRead_unknownNotification_returns404() throws Exception {
        mockCustomerAuth();
        doThrow(NotFoundException.of("Notification", UUID.randomUUID()))
            .when(markReadUseCase).markRead(any(), any());

        mockMvc.perform(put("/api/v1/notifications/" + UUID.randomUUID() + "/read")
                .header("Authorization", CUSTOMER_TOKEN))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /{id}/read returns 401 without token")
    void markRead_withoutToken_returns401() throws Exception {
        mockMvc.perform(put("/api/v1/notifications/" + UUID.randomUUID() + "/read"))
            .andExpect(status().isUnauthorized());
    }
}
