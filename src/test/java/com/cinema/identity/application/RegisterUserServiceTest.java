package com.cinema.identity.application;

import com.cinema.identity.application.port.in.RegisterUserUseCase;
import com.cinema.identity.application.port.in.RegisterUserUseCase.RegisterUserCommand;
import com.cinema.identity.application.port.out.NotificationRequestPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.service.UserAccountApplicationService;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PlainPassword;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.domain.ConflictException;
import com.cinema.shared.domain.InfrastructureException;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserAccountApplicationService#register(RegisterUserCommand)}.
 *
 * <p>Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6, 1.7
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterUserUseCase")
class RegisterUserServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private NotificationRequestPort notificationPort;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private RegisterUserUseCase service;

    @BeforeEach
    void setUp() {
        service = new UserAccountApplicationService(
            userRepository, passwordHasher, notificationPort, eventPublisher);
    }

    // -------------------------------------------------------------------------
    // Happy path
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("happy path: valid email + valid password → account saved, event published, welcome notification triggered, returns UserId")
    void happyPath_validInput_savesAccountAndPublishesEventAndNotifies() {
        // given
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(false);
        when(passwordHasher.hash(any(PlainPassword.class)))
            .thenReturn(new PasswordHash("$2a$10$hashedvalue"));

        RegisterUserCommand command = new RegisterUserCommand(
            "alice@example.com", "Secret1!", "Alice", "Smith");

        // when
        UserId userId = service.register(command);

        // then
        assertThat(userId).isNotNull();
        verify(userRepository).save(any());
        verify(eventPublisher).publishEvent(any(Object.class));
        verify(notificationPort).notifyWelcome(any(UserId.class));
    }

    // -------------------------------------------------------------------------
    // Duplicate email
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("duplicate email → throws ConflictException, save() NOT called")
    void duplicateEmail_throwsConflictException_saveNotCalled() {
        // given
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(true);

        RegisterUserCommand command = new RegisterUserCommand(
            "existing@example.com", "Secret1!", "Bob", "Jones");

        // when / then
        assertThatThrownBy(() -> service.register(command))
            .isInstanceOf(ConflictException.class);

        verify(userRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // PasswordHasherPort failure
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("PasswordHasherPort failure → throws InfrastructureException, no partial record saved")
    void hasherFailure_throwsInfrastructureException_saveNotCalled() {
        // given
        when(userRepository.existsByEmail(any(Email.class))).thenReturn(false);
        when(passwordHasher.hash(any(PlainPassword.class)))
            .thenThrow(new InfrastructureException("BCrypt service unavailable"));

        RegisterUserCommand command = new RegisterUserCommand(
            "carol@example.com", "Secret1!", "Carol", "White");

        // when / then
        assertThatThrownBy(() -> service.register(command))
            .isInstanceOf(InfrastructureException.class);

        verify(userRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // Invalid email format
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("invalid email format → throws ValidationException before any port is called")
    void invalidEmail_throwsValidationException_noPortCalled() {
        RegisterUserCommand command = new RegisterUserCommand(
            "not-an-email", "Secret1!", "Dave", "Brown");

        assertThatThrownBy(() -> service.register(command))
            .isInstanceOf(ValidationException.class);

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        verify(passwordHasher, never()).hash(any());
    }

    // -------------------------------------------------------------------------
    // Invalid password (too short)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("invalid password (too short) → throws ValidationException before any port is called")
    void invalidPassword_tooShort_throwsValidationException_noPortCalled() {
        RegisterUserCommand command = new RegisterUserCommand(
            "eve@example.com", "short", "Eve", "Green");

        assertThatThrownBy(() -> service.register(command))
            .isInstanceOf(ValidationException.class);

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        verify(passwordHasher, never()).hash(any());
    }

    // -------------------------------------------------------------------------
    // Invalid password (missing character class)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("invalid password (no uppercase) → throws ValidationException before any port is called")
    void invalidPassword_noUppercase_throwsValidationException_noPortCalled() {
        RegisterUserCommand command = new RegisterUserCommand(
            "frank@example.com", "secret1!", "Frank", "Black");

        assertThatThrownBy(() -> service.register(command))
            .isInstanceOf(ValidationException.class);

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
        verify(passwordHasher, never()).hash(any());
    }
}
