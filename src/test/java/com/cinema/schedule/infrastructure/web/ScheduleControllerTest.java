package com.cinema.schedule.infrastructure.web;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.schedule.application.port.in.AddMovieUseCase;
import com.cinema.schedule.application.port.in.AddScreeningUseCase;
import com.cinema.schedule.application.port.in.ConfigureDiscountUseCase;
import com.cinema.schedule.application.port.in.EditMovieUseCase;
import com.cinema.schedule.application.port.in.EditScreeningUseCase;
import com.cinema.schedule.application.port.in.GetScheduleUseCase;
import com.cinema.schedule.application.port.in.GetScreeningDetailsUseCase;
import com.cinema.schedule.application.port.in.RemoveMovieUseCase;
import com.cinema.schedule.application.port.in.RemoveScreeningUseCase;
import com.cinema.schedule.application.port.in.SetScreeningPriceUseCase;
import com.cinema.schedule.domain.AgeCategory;
import com.cinema.schedule.domain.BasePrice;
import com.cinema.schedule.domain.CinemaHall;
import com.cinema.schedule.domain.CinemaHallId;
import com.cinema.schedule.domain.Duration;
import com.cinema.schedule.domain.Genre;
import com.cinema.schedule.domain.Movie;
import com.cinema.schedule.domain.MovieDescription;
import com.cinema.schedule.domain.MovieId;
import com.cinema.schedule.domain.MovieTitle;
import com.cinema.schedule.domain.ScreeningId;
import com.cinema.schedule.domain.ScreeningTime;
import com.cinema.shared.domain.ConflictException;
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
import java.time.Instant;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice tests for {@link ScheduleController}.
 *
 * <p>Requirements: 4.1–4.8, 5.1–5.8, 6.1–6.5, 7.1–7.7
 */
@WebMvcTest(ScheduleController.class)
@Import(SecurityConfig.class)
@DisplayName("ScheduleController")
class ScheduleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Use cases
    @MockBean private GetScheduleUseCase getScheduleUseCase;
    @MockBean private GetScreeningDetailsUseCase getScreeningDetailsUseCase;
    @MockBean private AddMovieUseCase addMovieUseCase;
    @MockBean private EditMovieUseCase editMovieUseCase;
    @MockBean private RemoveMovieUseCase removeMovieUseCase;
    @MockBean private AddScreeningUseCase addScreeningUseCase;
    @MockBean private EditScreeningUseCase editScreeningUseCase;
    @MockBean private RemoveScreeningUseCase removeScreeningUseCase;
    @MockBean private SetScreeningPriceUseCase setScreeningPriceUseCase;
    @MockBean private ConfigureDiscountUseCase configureDiscountUseCase;

    // Security
    @MockBean private VerifyUserAccessUseCase verifyUserAccessUseCase;

    private static final String ADMIN_TOKEN = "Bearer admin.jwt.token";
    private static final String CUSTOMER_TOKEN = "Bearer customer.jwt.token";

    private void mockAdminAuth() {
        UserId adminId = UserId.generate();
        when(verifyUserAccessUseCase.verify(anyString(), any()))
            .thenReturn(new UserAccessData(adminId, UserRole.ADMIN));
    }

    private void mockCustomerAuth() {
        UserId customerId = UserId.generate();
        when(verifyUserAccessUseCase.verify(anyString(), any()))
            .thenReturn(new UserAccessData(customerId, UserRole.CUSTOMER));
    }

    // =========================================================================
    // GET /screenings
    // =========================================================================

    @Test
    @DisplayName("GET /screenings returns 200 with list")
    void getScreenings_returns200WithList() throws Exception {
        ScreeningId screeningId = ScreeningId.generate();
        GetScheduleUseCase.ScreeningSummary summary = new GetScheduleUseCase.ScreeningSummary(
            screeningId, "Inception", Instant.parse("2025-06-01T10:00:00Z"),
            "Hall 1", new BigDecimal("25.00"));

        when(getScheduleUseCase.getSchedule(any())).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/schedule/screenings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].movieTitle").value("Inception"))
            .andExpect(jsonPath("$[0].hallName").value("Hall 1"));
    }

    // =========================================================================
    // GET /screenings/{id}
    // =========================================================================

    @Test
    @DisplayName("GET /screenings/{id} returns 200 for known id")
    void getScreeningDetails_knownId_returns200() throws Exception {
        ScreeningId screeningId = ScreeningId.generate();
        MovieId movieId = MovieId.generate();
        CinemaHallId hallId = CinemaHallId.generate();

        Movie movie = Movie.reconstitute(movieId,
            new MovieTitle("Inception"),
            new MovieDescription("A thriller"),
            new Duration(148),
            Genre.THRILLER,
            AgeCategory.PG_13,
            true);

        CinemaHall hall = CinemaHall.reconstitute(hallId, "Hall 1", List.of());

        GetScreeningDetailsUseCase.ScreeningDetails details = new GetScreeningDetailsUseCase.ScreeningDetails(
            screeningId, movie, hall,
            new ScreeningTime(Instant.parse("2025-06-01T10:00:00Z"), Instant.parse("2025-06-01T12:00:00Z")),
            new BasePrice(new BigDecimal("25.00")),
            List.of()
        );

        when(getScreeningDetailsUseCase.getDetails(any())).thenReturn(details);

        mockMvc.perform(get("/api/v1/schedule/screenings/" + screeningId.value()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.movie.title").value("Inception"));
    }

    @Test
    @DisplayName("GET /screenings/{id} returns 404 for unknown id")
    void getScreeningDetails_unknownId_returns404() throws Exception {
        when(getScreeningDetailsUseCase.getDetails(any()))
            .thenThrow(NotFoundException.of("Screening", UUID.randomUUID()));

        mockMvc.perform(get("/api/v1/schedule/screenings/" + UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    // =========================================================================
    // POST /admin/movies
    // =========================================================================

    @Test
    @DisplayName("POST /admin/movies returns 201 with ADMIN token")
    void addMovie_adminToken_returns201() throws Exception {
        mockAdminAuth();
        MovieId movieId = MovieId.generate();
        when(addMovieUseCase.add(any())).thenReturn(movieId);

        String body = """
            {"title":"Inception","description":"A mind-bending thriller.","durationMin":148,"genre":"THRILLER","ageCategory":"PG_13"}
            """;

        mockMvc.perform(post("/api/v1/schedule/admin/movies")
                .header("Authorization", ADMIN_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.movieId").value(movieId.value().toString()));
    }

    @Test
    @DisplayName("POST /admin/movies returns 403 with CUSTOMER token")
    void addMovie_customerToken_returns403() throws Exception {
        mockCustomerAuth();

        String body = """
            {"title":"Inception","description":"A mind-bending thriller.","durationMin":148,"genre":"THRILLER","ageCategory":"PG_13"}
            """;

        mockMvc.perform(post("/api/v1/schedule/admin/movies")
                .header("Authorization", CUSTOMER_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /admin/movies returns 422 on invalid input (empty title)")
    void addMovie_invalidInput_returns422() throws Exception {
        mockAdminAuth();

        String body = """
            {"title":"","description":"A mind-bending thriller.","durationMin":148,"genre":"THRILLER","ageCategory":"PG_13"}
            """;

        mockMvc.perform(post("/api/v1/schedule/admin/movies")
                .header("Authorization", ADMIN_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity());
    }

    // =========================================================================
    // DELETE /admin/movies/{id}
    // =========================================================================

    @Test
    @DisplayName("DELETE /admin/movies/{id} returns 204 on success")
    void removeMovie_success_returns204() throws Exception {
        mockAdminAuth();
        doNothing().when(removeMovieUseCase).remove(any());

        mockMvc.perform(delete("/api/v1/schedule/admin/movies/" + UUID.randomUUID())
                .header("Authorization", ADMIN_TOKEN))
            .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /admin/movies/{id} returns 409 when has screenings")
    void removeMovie_hasScreenings_returns409() throws Exception {
        mockAdminAuth();
        doThrow(new ConflictException("Has active screenings"))
            .when(removeMovieUseCase).remove(any());

        mockMvc.perform(delete("/api/v1/schedule/admin/movies/" + UUID.randomUUID())
                .header("Authorization", ADMIN_TOKEN))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("DELETE /admin/movies/{id} returns 404 for unknown id")
    void removeMovie_unknownId_returns404() throws Exception {
        mockAdminAuth();
        doThrow(NotFoundException.of("Movie", UUID.randomUUID()))
            .when(removeMovieUseCase).remove(any());

        mockMvc.perform(delete("/api/v1/schedule/admin/movies/" + UUID.randomUUID())
                .header("Authorization", ADMIN_TOKEN))
            .andExpect(status().isNotFound());
    }

    // =========================================================================
    // POST /admin/screenings
    // =========================================================================

    @Test
    @DisplayName("POST /admin/screenings returns 201 on valid input")
    void addScreening_valid_returns201() throws Exception {
        mockAdminAuth();
        ScreeningId screeningId = ScreeningId.generate();
        when(addScreeningUseCase.add(any())).thenReturn(screeningId);

        String body = String.format("""
            {"movieId":"%s","cinemaHallId":"%s","startTime":"2025-06-01T10:00:00Z","endTime":"2025-06-01T12:00:00Z","basePrice":25.00}
            """, UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/api/v1/schedule/admin/screenings")
                .header("Authorization", ADMIN_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.screeningId").value(screeningId.value().toString()));
    }

    @Test
    @DisplayName("POST /admin/screenings returns 409 on collision")
    void addScreening_collision_returns409() throws Exception {
        mockAdminAuth();
        when(addScreeningUseCase.add(any()))
            .thenThrow(new ConflictException("Screening collision"));

        String body = String.format("""
            {"movieId":"%s","cinemaHallId":"%s","startTime":"2025-06-01T10:00:00Z","endTime":"2025-06-01T12:00:00Z","basePrice":25.00}
            """, UUID.randomUUID(), UUID.randomUUID());

        mockMvc.perform(post("/api/v1/schedule/admin/screenings")
                .header("Authorization", ADMIN_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict());
    }

    // =========================================================================
    // PUT /admin/discounts/{ticketType}
    // =========================================================================

    @Test
    @DisplayName("PUT /admin/discounts/{ticketType} returns 200 on valid fraction")
    void configureDiscount_valid_returns200() throws Exception {
        mockAdminAuth();
        doNothing().when(configureDiscountUseCase).configure(any(), any());

        String body = """
            {"fraction":0.20}
            """;

        mockMvc.perform(put("/api/v1/schedule/admin/discounts/STUDENT")
                .header("Authorization", ADMIN_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /admin/discounts/{ticketType} returns 422 on invalid fraction (>1.0)")
    void configureDiscount_invalidFraction_returns422() throws Exception {
        mockAdminAuth();

        String body = """
            {"fraction":1.5}
            """;

        mockMvc.perform(put("/api/v1/schedule/admin/discounts/STUDENT")
                .header("Authorization", ADMIN_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity());
    }
}
