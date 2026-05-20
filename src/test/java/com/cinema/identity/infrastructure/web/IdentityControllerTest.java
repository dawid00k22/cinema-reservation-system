package com.cinema.identity.infrastructure.web;

import com.cinema.identity.application.port.in.ChangePasswordUseCase;
import com.cinema.identity.application.port.in.GetUserAccountUseCase;
import com.cinema.identity.application.port.in.LoginUserUseCase;
import com.cinema.identity.application.port.in.RegisterUserUseCase;
import com.cinema.identity.application.port.in.UpdateProfileUseCase;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import com.cinema.shared.domain.ConflictException;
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

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller slice tests for {@link IdentityController}.
 *
 * <p>Requirements: 1.1–1.7, 2.1–2.6, 3.1–3.7
 */
@WebMvcTest(IdentityController.class)
@Import(SecurityConfig.class)
@DisplayName("IdentityController")
class IdentityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RegisterUserUseCase registerUserUseCase;

    @MockBean
    private LoginUserUseCase loginUserUseCase;

    @MockBean
    private GetUserAccountUseCase getUserAccountUseCase;

    @MockBean
    private UpdateProfileUseCase updateProfileUseCase;

    @MockBean
    private ChangePasswordUseCase changePasswordUseCase;

    // VerifyUserAccessUseCase is needed by JwtAuthenticationFilter (loaded via SecurityConfig)
    @MockBean
    private VerifyUserAccessUseCase verifyUserAccessUseCase;

    // =========================================================================
    // POST /api/v1/identity/register
    // =========================================================================

    @Test
    @DisplayName("POST /register returns 201 with userId on valid input")
    void register_validInput_returns201WithUserId() throws Exception {
        UserId userId = UserId.generate();
        when(registerUserUseCase.register(any())).thenReturn(userId);

        String body = """
            {"email":"user@example.com","password":"P@ssw0rd!","firstName":"Alice","lastName":"Smith"}
            """;

        mockMvc.perform(post("/api/v1/identity/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.userId").value(userId.value().toString()));
    }

    @Test
    @DisplayName("POST /register returns 422 on invalid email")
    void register_invalidEmail_returns422() throws Exception {
        String body = """
            {"email":"not-an-email","password":"P@ssw0rd!","firstName":"Alice","lastName":"Smith"}
            """;

        mockMvc.perform(post("/api/v1/identity/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /register returns 422 on weak password (too short)")
    void register_weakPassword_returns422() throws Exception {
        String body = """
            {"email":"user@example.com","password":"short","firstName":"Alice","lastName":"Smith"}
            """;

        mockMvc.perform(post("/api/v1/identity/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("POST /register returns 409 on duplicate email")
    void register_duplicateEmail_returns409() throws Exception {
        when(registerUserUseCase.register(any()))
            .thenThrow(new ConflictException("Email already in use"));

        String body = """
            {"email":"user@example.com","password":"P@ssw0rd!","firstName":"Alice","lastName":"Smith"}
            """;

        mockMvc.perform(post("/api/v1/identity/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /register returns 400 on malformed JSON")
    void register_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/identity/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
            .andExpect(status().isBadRequest());
    }

    // =========================================================================
    // POST /api/v1/identity/login
    // =========================================================================

    @Test
    @DisplayName("POST /login returns 200 with token on valid credentials")
    void login_validCredentials_returns200WithToken() throws Exception {
        UserId userId = UserId.generate();
        Instant expiresAt = Instant.now().plusSeconds(3600);
        AuthToken token = new AuthToken("jwt.token.here", userId, UserRole.CUSTOMER, expiresAt);
        when(loginUserUseCase.login(any())).thenReturn(token);

        String body = """
            {"email":"user@example.com","password":"P@ssw0rd!"}
            """;

        mockMvc.perform(post("/api/v1/identity/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("jwt.token.here"))
            .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    @DisplayName("POST /login returns 401 on invalid credentials")
    void login_invalidCredentials_returns401() throws Exception {
        when(loginUserUseCase.login(any()))
            .thenThrow(AuthenticationException.invalidCredentials());

        String body = """
            {"email":"user@example.com","password":"WrongPass1!"}
            """;

        mockMvc.perform(post("/api/v1/identity/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // GET /api/v1/identity/profile
    // =========================================================================

    @Test
    @DisplayName("GET /profile returns 200 with profile data when authenticated")
    void getProfile_authenticated_returns200() throws Exception {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);
        when(verifyUserAccessUseCase.verify(anyString(), any())).thenReturn(accessData);

        GetUserAccountUseCase.UserAccountData accountData = new GetUserAccountUseCase.UserAccountData(
            userId,
            new Email("user@example.com"),
            new FirstName("Alice"),
            new LastName("Smith"),
            UserRole.CUSTOMER
        );
        when(getUserAccountUseCase.get(userId)).thenReturn(accountData);

        mockMvc.perform(get("/api/v1/identity/profile")
                .header("Authorization", "Bearer valid.jwt.token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("user@example.com"))
            .andExpect(jsonPath("$.firstName").value("Alice"))
            .andExpect(jsonPath("$.lastName").value("Smith"))
            .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    @DisplayName("GET /profile returns 401 without token")
    void getProfile_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/identity/profile"))
            .andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // PUT /api/v1/identity/profile
    // =========================================================================

    @Test
    @DisplayName("PUT /profile returns 200 on valid update when authenticated")
    void updateProfile_validInput_returns200() throws Exception {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);
        when(verifyUserAccessUseCase.verify(anyString(), any())).thenReturn(accessData);
        doNothing().when(updateProfileUseCase).update(any());

        String body = """
            {"firstName":"Bob","lastName":"Jones"}
            """;

        mockMvc.perform(put("/api/v1/identity/profile")
                .header("Authorization", "Bearer valid.jwt.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /profile returns 422 on empty firstName")
    void updateProfile_emptyFirstName_returns422() throws Exception {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);
        when(verifyUserAccessUseCase.verify(anyString(), any())).thenReturn(accessData);

        String body = """
            {"firstName":"","lastName":"Jones"}
            """;

        mockMvc.perform(put("/api/v1/identity/profile")
                .header("Authorization", "Bearer valid.jwt.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("PUT /profile returns 401 without token")
    void updateProfile_noToken_returns401() throws Exception {
        String body = """
            {"firstName":"Bob","lastName":"Jones"}
            """;

        mockMvc.perform(put("/api/v1/identity/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }

    // =========================================================================
    // PUT /api/v1/identity/profile/password
    // =========================================================================

    @Test
    @DisplayName("PUT /profile/password returns 200 on valid change when authenticated")
    void changePassword_validInput_returns200() throws Exception {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);
        when(verifyUserAccessUseCase.verify(anyString(), any())).thenReturn(accessData);
        doNothing().when(changePasswordUseCase).change(any());

        String body = """
            {"currentPassword":"OldP@ss1!","newPassword":"NewP@ss1!"}
            """;

        mockMvc.perform(put("/api/v1/identity/profile/password")
                .header("Authorization", "Bearer valid.jwt.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PUT /profile/password returns 422 on policy violation (too short)")
    void changePassword_policyViolation_returns422() throws Exception {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);
        when(verifyUserAccessUseCase.verify(anyString(), any())).thenReturn(accessData);

        String body = """
            {"currentPassword":"OldP@ss1!","newPassword":"short"}
            """;

        mockMvc.perform(put("/api/v1/identity/profile/password")
                .header("Authorization", "Bearer valid.jwt.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("PUT /profile/password returns 401 without token")
    void changePassword_noToken_returns401() throws Exception {
        String body = """
            {"currentPassword":"OldP@ss1!","newPassword":"NewP@ss1!"}
            """;

        mockMvc.perform(put("/api/v1/identity/profile/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isUnauthorized());
    }
}
