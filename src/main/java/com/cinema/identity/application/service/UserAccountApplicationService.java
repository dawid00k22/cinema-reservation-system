package com.cinema.identity.application.service;

import com.cinema.identity.application.port.in.ChangePasswordUseCase;
import com.cinema.identity.application.port.in.GetUserAccountUseCase;
import com.cinema.identity.application.port.in.RegisterUserUseCase;
import com.cinema.identity.application.port.in.UpdateProfileUseCase;
import com.cinema.identity.application.port.out.NotificationRequestPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PasswordPolicy;
import com.cinema.identity.domain.PlainPassword;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRegistered;
import com.cinema.identity.domain.UserRegistrationPolicy;
import com.cinema.identity.domain.PasswordChanged;
import com.cinema.shared.domain.NotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;

/**
 * Application service implementing user account management use cases.
 *
 * <p>Implements: {@link RegisterUserUseCase}, {@link UpdateProfileUseCase},
 * {@link ChangePasswordUseCase}, {@link GetUserAccountUseCase}.
 *
 * <p>Requirements: 1.1, 1.2, 1.5, 1.6, 1.7, 3.1–3.7
 */
public class UserAccountApplicationService
    implements RegisterUserUseCase, UpdateProfileUseCase, ChangePasswordUseCase, GetUserAccountUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final NotificationRequestPort notificationPort;
    private final ApplicationEventPublisher eventPublisher;

    public UserAccountApplicationService(UserRepositoryPort userRepository,
                                         PasswordHasherPort passwordHasher,
                                         NotificationRequestPort notificationPort,
                                         ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.notificationPort = notificationPort;
        this.eventPublisher = eventPublisher;
    }

    // -------------------------------------------------------------------------
    // RegisterUserUseCase
    // -------------------------------------------------------------------------

    /**
     * Registers a new user account.
     *
     * <p>Flow:
     * <ol>
     *   <li>Validate email and password format (value object constructors + PasswordPolicy)</li>
     *   <li>Check email uniqueness via {@link UserRegistrationPolicy}</li>
     *   <li>Hash the password via {@link PasswordHasherPort}</li>
     *   <li>Create and persist the {@link UserAccount}</li>
     *   <li>Publish {@link UserRegistered} domain event</li>
     *   <li>Trigger welcome notification</li>
     * </ol>
     *
     * <p>Requirements: 1.1–1.7
     */
    @Override
    public UserId register(RegisterUserCommand command) {
        // 1. Validate format — value object constructors throw ValidationException on invalid input
        Email email = new Email(command.email());
        PlainPassword plainPassword = new PlainPassword(command.plainPassword());
        new PasswordPolicy().validate(plainPassword);
        FirstName firstName = new FirstName(command.firstName());
        LastName lastName = new LastName(command.lastName());

        // 2. Check email uniqueness (req 1.2)
        new UserRegistrationPolicy().validateEmailUniqueness(userRepository.existsByEmail(email));

        // 3. Hash password — may throw InfrastructureException (req 1.6)
        PasswordHash passwordHash = passwordHasher.hash(plainPassword);

        // 4. Create and persist account
        UserAccount account = UserAccount.create(email, passwordHash, firstName, lastName);
        userRepository.save(account);

        // 5. Publish domain event (req 15.4)
        eventPublisher.publishEvent(new UserRegistered(account.getId(), email, Instant.now()));

        // 6. Trigger welcome notification (req 1.7)
        notificationPort.notifyWelcome(account.getId());

        return account.getId();
    }

    // -------------------------------------------------------------------------
    // UpdateProfileUseCase
    // -------------------------------------------------------------------------

    /**
     * Updates the user's first and last name.
     *
     * <p>Requirements: 3.1, 3.2, 3.6
     */
    @Override
    public void update(UpdateProfileCommand command) {
        UserAccount account = findAccountOrThrow(command.userId());

        // Value object constructors throw ValidationException on invalid input (req 3.2)
        FirstName firstName = new FirstName(command.firstName());
        LastName lastName = new LastName(command.lastName());

        account.updateProfile(firstName, lastName);
        userRepository.save(account);

        // Trigger security notification (req 3.6)
        notificationPort.notifyProfileChanged(command.userId());
    }

    // -------------------------------------------------------------------------
    // ChangePasswordUseCase
    // -------------------------------------------------------------------------

    /**
     * Changes the user's password after verifying the current password.
     *
     * <p>Requirements: 3.3, 3.4, 3.5, 3.7
     */
    @Override
    public void change(ChangePasswordCommand command) {
        UserAccount account = findAccountOrThrow(command.userId());

        PlainPassword currentPassword = new PlainPassword(command.currentPassword());
        PlainPassword newPassword = new PlainPassword(command.newPassword());

        // Delegates to domain: verifies current password and validates new password policy
        // Throws ValidationException if current password is wrong (req 3.4)
        // Throws ValidationException if new password violates policy (req 3.5)
        account.changePassword(currentPassword, newPassword, passwordHasher);

        userRepository.save(account);

        // Publish domain event (req 15.4)
        eventPublisher.publishEvent(new PasswordChanged(command.userId(), Instant.now()));

        // Trigger security notification (req 3.7)
        notificationPort.notifyPasswordChanged(command.userId());
    }

    // -------------------------------------------------------------------------
    // GetUserAccountUseCase
    // -------------------------------------------------------------------------

    /**
     * Returns the account data for the given user.
     *
     * <p>Requirements: 3.1
     */
    @Override
    public UserAccountData get(UserId userId) {
        UserAccount account = findAccountOrThrow(userId);
        return new UserAccountData(
            account.getId(),
            account.getEmail(),
            account.getFirstName(),
            account.getLastName(),
            account.getRole()
        );
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private UserAccount findAccountOrThrow(UserId userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> NotFoundException.of("UserAccount", userId));
    }
}
