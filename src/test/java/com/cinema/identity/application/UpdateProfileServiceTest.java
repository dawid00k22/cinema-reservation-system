package com.cinema.identity.application;

import com.cinema.identity.application.port.in.UpdateProfileUseCase;
import com.cinema.identity.application.port.in.UpdateProfileUseCase.UpdateProfileCommand;
import com.cinema.identity.application.port.out.NotificationRequestPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.service.UserAccountApplicationService;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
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
 * Unit tests for {@link UserAccountApplicationService#update(UpdateProfileCommand)}.
 *
 * <p>Requirements: 3.1, 3.2, 3.6
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UpdateProfileUseCase")
class UpdateProfileServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordHasherPort passwordHasher;

    @Mock
    private NotificationRequestPort notificationPort;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private UpdateProfileUseCase service;

    private UserId userId;
    private UserAccount existingAccount;

    @BeforeEach
    void setUp() {
        service = new UserAccountApplicationService(
            userRepository, passwordHasher, notificationPort, eventPublisher);

        userId = UserId.generate();
        existingAccount = UserAccount.reconstitute(
            userId,
            new Email("alice@example.com"),
            new PasswordHash("$2a$10$hashedvalue"),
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
    @DisplayName("valid firstName + lastName → save() called with updated account, security notification triggered")
    void validUpdate_savesAccountAndNotifies() {
        // given
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingAccount));

        UpdateProfileCommand command = new UpdateProfileCommand(userId, "Alicia", "Johnson");

        // when
        service.update(command);

        // then
        verify(userRepository).save(existingAccount);
        verify(notificationPort).notifyProfileChanged(userId);
    }

    // -------------------------------------------------------------------------
    // Empty firstName
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("empty firstName → throws ValidationException, save() NOT called")
    void emptyFirstName_throwsValidationException_saveNotCalled() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(existingAccount));

        UpdateProfileCommand command = new UpdateProfileCommand(userId, "", "Johnson");

        assertThatThrownBy(() -> service.update(command))
            .isInstanceOf(ValidationException.class);

        verify(userRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // User not found
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("user not found → throws NotFoundException, save() NOT called")
    void userNotFound_throwsNotFoundException_saveNotCalled() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        UpdateProfileCommand command = new UpdateProfileCommand(userId, "Alice", "Smith");

        assertThatThrownBy(() -> service.update(command))
            .isInstanceOf(NotFoundException.class);

        verify(userRepository, never()).save(any());
    }
}
