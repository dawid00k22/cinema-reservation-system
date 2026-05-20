package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;

import java.time.Instant;
import java.util.Objects;

/**
 * Aggregate root representing a registered user account.
 *
 * <p>Invariants:
 * <ul>
 *   <li>Every account has a unique {@link UserId} generated at creation time.</li>
 *   <li>New accounts are always assigned the {@link UserRole#CUSTOMER} role.</li>
 *   <li>Passwords are never stored in plain text — only as a {@link PasswordHash}.</li>
 * </ul>
 *
 * <p>Requirements: 1.1, 1.5, 3.1, 3.3, 3.4
 */
public class UserAccount {

    private final UserId id;
    private Email email;
    private PasswordHash passwordHash;
    private FirstName firstName;
    private LastName lastName;
    private final UserRole role;
    private final Instant createdAt;

    /** Private constructor — use {@link #create} factory method. */
    private UserAccount(UserId id, Email email, PasswordHash passwordHash,
                        FirstName firstName, LastName lastName,
                        UserRole role, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
        this.firstName = Objects.requireNonNull(firstName, "firstName must not be null");
        this.lastName = Objects.requireNonNull(lastName, "lastName must not be null");
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * Factory method that creates a new {@link UserAccount} with the {@link UserRole#CUSTOMER} role.
     *
     * @param email        validated email address
     * @param passwordHash pre-hashed password (never plain text)
     * @param firstName    user's first name
     * @param lastName     user's last name
     * @return a new {@link UserAccount} with a generated {@link UserId} and current timestamp
     */
    public static UserAccount create(Email email, PasswordHash passwordHash,
                                     FirstName firstName, LastName lastName) {
        return new UserAccount(
            UserId.generate(),
            email,
            passwordHash,
            firstName,
            lastName,
            UserRole.CUSTOMER,
            Instant.now()
        );
    }

    /**
     * Reconstructs a {@link UserAccount} from persisted state (used by repository adapters).
     */
    public static UserAccount reconstitute(UserId id, Email email, PasswordHash passwordHash,
                                           FirstName firstName, LastName lastName,
                                           UserRole role, Instant createdAt) {
        return new UserAccount(id, email, passwordHash, firstName, lastName, role, createdAt);
    }

    // -------------------------------------------------------------------------
    // Domain behaviour
    // -------------------------------------------------------------------------

    /**
     * Changes the user's password after verifying the current password.
     *
     * <p>The new password is validated against {@link PasswordPolicy} before hashing.
     *
     * @param currentPassword the user's current plain-text password
     * @param newPassword     the desired new plain-text password
     * @param hasher          port used to verify and hash passwords
     * @throws ValidationException if the current password is incorrect or the new password
     *                             violates the {@link PasswordPolicy}
     */
    public void changePassword(PlainPassword currentPassword, PlainPassword newPassword,
                               PasswordHasherPort hasher) {
        if (!hasher.verify(currentPassword, this.passwordHash)) {
            throw new ValidationException("Current password is incorrect");
        }
        new PasswordPolicy().validate(newPassword);
        this.passwordHash = hasher.hash(newPassword);
    }

    /**
     * Updates the user's profile with a new first and last name.
     *
     * <p>Validation is performed by the {@link FirstName} and {@link LastName} value objects.
     *
     * @param firstName new first name
     * @param lastName  new last name
     * @throws ValidationException if either name is invalid
     */
    public void updateProfile(FirstName firstName, LastName lastName) {
        // Value object constructors throw ValidationException on invalid input
        this.firstName = Objects.requireNonNull(firstName, "firstName must not be null");
        this.lastName = Objects.requireNonNull(lastName, "lastName must not be null");
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public UserId getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    public FirstName getFirstName() {
        return firstName;
    }

    public LastName getLastName() {
        return lastName;
    }

    public UserRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
