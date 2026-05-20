package com.cinema.identity.application;

import com.cinema.identity.application.port.in.ChangePasswordUseCase;
import com.cinema.identity.application.port.in.ChangePasswordUseCase.ChangePasswordCommand;
import com.cinema.identity.application.port.out.NotificationRequestPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.service.UserAccountApplicationService;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PlainPassword;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.NotFoundException;
import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserAccountApplicationService#change(ChangePasswordCommand)}.
 *
 * <p>Requirements: 3.3, 3.4, 3.5, 3.7
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ChangePasswordUseCase")
class ChangePasswordServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private NotificationRequestPort notificationPort;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ChangePasswordUseCase service;

    private UserId userId;
    private PasswordHash originalHash;
    private UserAccount existingAccount;

    @BeforeEach
    void setUp() {
        service = new UserAccountApplicationService(
            userRepository, passwordHasher, notificationPort, eventPublisher);

        userId = UserId.generate();
        originalHash = new PasswordHash("$2a$10$originalHash");
        existingAccount = UserAccount.reconstitute(
            userId,
            new Email("alice@example.com"),
            originalHash,
            new FirstName("Alice"),
            new LastName("Smith"),
            UserRole.CUSTOMER,
            Instant.now()
        );
    }

    // -------------------------------------------------------------------------
    // Happy path
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("correct current password + valid new password → save() called with new hash, security notification triggered")
    void correctCurrentPassword_validNewPassword_savesAndNotifies() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingAccount));
        // verify returns true for correct current password
        when(passwordHasher.verify(any(PlainPassword.class), any(PasswordHash.class))).thenReturn(true);
        when(passwordHasher.hash(any(PlainPassword.class)))
            .thenReturn(new PasswordHash("$2a$10$newHash"));

        ChangePasswordCommand command = new ChangePasswordCommand(userId, "OldPass1!", "NewPass2@");

        // when
        service.change(command);

        // then
        verify(userRepository).save(existingAccount);
        verify(notificationPort).notifyPasswordChanged(userId);
        verify(eventPublisher).publishEvent(any(Object.class));
    }

    // -------------------------------------------------------------------------
    // Wrong current password
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("wrong current password → throws ValidationException, save() NOT called, hash unchanged")
    void wrongCurrentPassword_throwsValidationException_saveNotCalled() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingAccount));
        when(passwordHasher.verify(any(PlainPassword.class), any(PasswordHash.class))).thenReturn(false);

        ChangePasswordCommand command = new ChangePasswordCommand(userId, "WrongPass1!", "NewPass2@");

        // when / then
        assertThatThrownBy(() -> service.change(command))
            .isInstanceOf(ValidationException.class);

        verify(userRepository, never()).save(any());
        // hash must remain unchanged
        assert existingAccount.getPasswordHash().equals(originalHash);
    }

    // -------------------------------------------------------------------------
    // New password violates PasswordPolicy
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("new password violates PasswordPolicy → throws ValidationException, save() NOT called")
    void newPasswordViolatesPolicy_throwsValidationException_saveNotCalled() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingAccount));
        when(passwordHasher.verify(any(PlainPassword.class), any(PasswordHash.class))).thenReturn(true);

        // "short" is too short (< 8 chars) and missing required character classes
        ChangePasswordCommand command = new ChangePasswordCommand(userId, "OldPass1!", "short");

        // when / then
        assertThatThrownBy(() -> service.change(command))
            .isInstanceOf(ValidationException.class);

        verify(userRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // User not found
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("user not found → throws NotFoundException")
    void userNotFound_throwsNotFoundException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ChangePasswordCommand command = new ChangePasswordCommand(userId, "OldPass1!", "NewPass2@");

        assertThatThrownBy(() -> service.change(command))
            .isInstanceOf(NotFoundException.class);

        verify(userRepository, never()).save(any());
    }
}
