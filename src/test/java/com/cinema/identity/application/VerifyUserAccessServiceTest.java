package com.cinema.identity.application;

import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.out.TokenProviderPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.service.AuthenticationApplicationService;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import com.cinema.shared.domain.AuthorizationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthenticationApplicationService#verify(String, UserRole)}.
 *
 * <p>Requirements: 2.4, 2.5, 2.6
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("VerifyUserAccessUseCase")
class VerifyUserAccessServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private TokenProviderPort tokenProvider;

    private VerifyUserAccessUseCase service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationApplicationService(userRepository, passwordHasher, tokenProvider);
    }

    // -------------------------------------------------------------------------
    // Valid token + matching role
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("valid token + matching role → returns UserAccessData with correct UserId and UserRole")
    void validToken_matchingRole_returnsUserAccessData() {
        // given
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);

        when(tokenProvider.validate(anyString())).thenReturn(accessData);

        // when
        UserAccessData result = service.verify("valid.jwt.token", UserRole.CUSTOMER);

        // then
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.userRole()).isEqualTo(UserRole.CUSTOMER);
    }

    // -------------------------------------------------------------------------
    // Valid token + insufficient role
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("valid token + insufficient role → throws AuthorizationException (403)")
    void validToken_insufficientRole_throwsAuthorizationException() {
        // given — user has CUSTOMER role but ADMIN is required
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.CUSTOMER);

        when(tokenProvider.validate(anyString())).thenReturn(accessData);

        // when / then
        assertThatThrownBy(() -> service.verify("valid.jwt.token", UserRole.ADMIN))
            .isInstanceOf(AuthorizationException.class);
    }

    // -------------------------------------------------------------------------
    // Expired token
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("expired token → throws AuthenticationException (401)")
    void expiredToken_throwsAuthenticationException() {
        when(tokenProvider.validate(anyString()))
            .thenThrow(AuthenticationException.tokenExpired());

        assertThatThrownBy(() -> service.verify("expired.jwt.token", UserRole.CUSTOMER))
            .isInstanceOf(AuthenticationException.class);
    }

    // -------------------------------------------------------------------------
    // Invalid signature
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("invalid signature → throws AuthenticationException (401)")
    void invalidSignature_throwsAuthenticationException() {
        when(tokenProvider.validate(anyString()))
            .thenThrow(AuthenticationException.tokenInvalid());

        assertThatThrownBy(() -> service.verify("tampered.jwt.token", UserRole.CUSTOMER))
            .isInstanceOf(AuthenticationException.class);
    }

    // -------------------------------------------------------------------------
    // ADMIN token accessing ADMIN resource
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("ADMIN token + ADMIN required role → returns UserAccessData")
    void adminToken_adminRoleRequired_returnsUserAccessData() {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.ADMIN);

        when(tokenProvider.validate(anyString())).thenReturn(accessData);

        UserAccessData result = service.verify("admin.jwt.token", UserRole.ADMIN);

        assertThat(result.userRole()).isEqualTo(UserRole.ADMIN);
    }

    // -------------------------------------------------------------------------
    // ADMIN token accessing CUSTOMER resource (ADMIN has sufficient privileges)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("ADMIN token + CUSTOMER required role → returns UserAccessData (ADMIN satisfies CUSTOMER requirement)")
    void adminToken_customerRoleRequired_returnsUserAccessData() {
        UserId userId = UserId.generate();
        UserAccessData accessData = new UserAccessData(userId, UserRole.ADMIN);

        when(tokenProvider.validate(anyString())).thenReturn(accessData);

        UserAccessData result = service.verify("admin.jwt.token", UserRole.CUSTOMER);

        assertThat(result.userRole()).isEqualTo(UserRole.ADMIN);
    }
}
