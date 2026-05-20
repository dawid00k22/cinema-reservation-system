package com.cinema.identity.application;

import com.cinema.identity.application.port.in.LoginUserUseCase;
import com.cinema.identity.application.port.in.LoginUserUseCase.LoginCommand;
import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.out.TokenProviderPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.service.AuthenticationApplicationService;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PlainPassword;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthenticationApplicationService#login(LoginCommand)}.
 *
 * <p>Requirements: 2.1, 2.2, 2.3
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LoginUserUseCase")
class LoginUserServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private TokenProviderPort tokenProvider;

    private LoginUserUseCase service;

    @BeforeEach
    void setUp() {
        service = new AuthenticationApplicationService(userRepository, passwordHasher, tokenProvider);
    }

    // -------------------------------------------------------------------------
    // Happy path
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("valid credentials → returns AuthToken containing correct UserId and UserRole")
    void validCredentials_returnsAuthToken() {
        // given
        UserId userId = UserId.generate();
        PasswordHash hash = new PasswordHash("$2a$10$hashedvalue");
        UserAccount account = UserAccount.reconstitute(
            userId,
            new Email("alice@example.com"),
            hash,
            new com.cinema.identity.domain.FirstName("Alice"),
            new com.cinema.identity.domain.LastName("Smith"),
            UserRole.CUSTOMER,
            Instant.now()
        );

        AuthToken expectedToken = new AuthToken(
            "raw.jwt.token", userId, UserRole.CUSTOMER, Instant.now().plusSeconds(3600));

        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.of(account));
        when(passwordHasher.verify(any(PlainPassword.class), any(PasswordHash.class))).thenReturn(true);
        when(tokenProvider.generate(userId, UserRole.CUSTOMER)).thenReturn(expectedToken);

        // when
        AuthToken token = service.login(new LoginCommand("alice@example.com", "Secret1!"));

        // then
        assertThat(token).isNotNull();
        assertThat(token.userId()).isEqualTo(userId);
        assertThat(token.userRole()).isEqualTo(UserRole.CUSTOMER);
    }

    // -------------------------------------------------------------------------
    // Unknown email
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("unknown email → throws AuthenticationException with generic message (req 2.2)")
    void unknownEmail_throwsAuthenticationException() {
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginCommand("unknown@example.com", "Secret1!")))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Invalid credentials");
    }

    // -------------------------------------------------------------------------
    // Wrong password
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("wrong password → throws same AuthenticationException with identical message (req 2.3)")
    void wrongPassword_throwsSameAuthenticationException() {
        // given
        UserId userId = UserId.generate();
        PasswordHash hash = new PasswordHash("$2a$10$hashedvalue");
        UserAccount account = UserAccount.reconstitute(
            userId,
            new Email("bob@example.com"),
            hash,
            new com.cinema.identity.domain.FirstName("Bob"),
            new com.cinema.identity.domain.LastName("Jones"),
            UserRole.CUSTOMER,
            Instant.now()
        );

        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.of(account));
        when(passwordHasher.verify(any(PlainPassword.class), any(PasswordHash.class))).thenReturn(false);

        // when / then
        assertThatThrownBy(() -> service.login(new LoginCommand("bob@example.com", "WrongPass1!")))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Invalid credentials");
    }

    // -------------------------------------------------------------------------
    // Verify that unknown email and wrong password produce identical messages
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("unknown email and wrong password produce identical error messages (req 2.2, 2.3)")
    void unknownEmailAndWrongPassword_produceIdenticalMessages() {
        // unknown email case
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.empty());
        String unknownEmailMessage = null;
        try {
            service.login(new LoginCommand("nobody@example.com", "Secret1!"));
        } catch (AuthenticationException e) {
            unknownEmailMessage = e.getMessage();
        }

        // wrong password case
        UserId userId = UserId.generate();
        PasswordHash hash = new PasswordHash("$2a$10$hashedvalue");
        UserAccount account = UserAccount.reconstitute(
            userId,
            new Email("carol@example.com"),
            hash,
            new com.cinema.identity.domain.FirstName("Carol"),
            new com.cinema.identity.domain.LastName("White"),
            UserRole.CUSTOMER,
            Instant.now()
        );
        when(userRepository.findByEmail(any(Email.class))).thenReturn(Optional.of(account));
        when(passwordHasher.verify(any(PlainPassword.class), any(PasswordHash.class))).thenReturn(false);
        String wrongPasswordMessage = null;
        try {
            service.login(new LoginCommand("carol@example.com", "WrongPass1!"));
        } catch (AuthenticationException e) {
            wrongPasswordMessage = e.getMessage();
        }

        assertThat(unknownEmailMessage).isNotNull();
        assertThat(unknownEmailMessage).isEqualTo(wrongPasswordMessage);
    }

    // -------------------------------------------------------------------------
    // VerifyUserAccessUseCase — expired/invalid token
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("expired/invalid token → VerifyUserAccessUseCase throws AuthenticationException")
    void expiredToken_verifyAccessThrowsAuthenticationException() {
        // given — tokenProvider.validate throws on expired token
        when(tokenProvider.validate(any(String.class)))
            .thenThrow(AuthenticationException.tokenExpired());

        AuthenticationApplicationService authService =
            (AuthenticationApplicationService) service;

        // when / then
        assertThatThrownBy(() -> authService.verify("expired.jwt.token", UserRole.CUSTOMER))
            .isInstanceOf(AuthenticationException.class);
    }
}
