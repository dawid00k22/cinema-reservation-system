package com.cinema.identity.domain;

import com.cinema.shared.domain.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for the {@link UserAccount} aggregate.
 *
 * <p>Tests cover aggregate creation, password change, and profile update.
 * Written in TDD Red phase — these tests drive the implementation of {@link UserAccount}.
 *
 * <p>Requirements: 1.1, 3.1, 3.3, 3.4
 */
@DisplayName("UserAccount aggregate")
class UserAccountTest {

    /** Stub PasswordHasherPort that stores the plain text as the "hash" for test simplicity. */
    private PasswordHasherPort hasher;

    @BeforeEach
    void setUp() {
        hasher = new PasswordHasherPort() {
            @Override
            public PasswordHash hash(PlainPassword password) {
                return new PasswordHash("hashed:" + password.value());
            }

            @Override
            public boolean verify(PlainPassword password, PasswordHash hash) {
                return hash.value().equals("hashed:" + password.value());
            }
        };
    }

    // -------------------------------------------------------------------------
    // Factory method — creation
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("creates UserAccount with CUSTOMER role when all fields are valid")
    void createsUserAccountWithCustomerRole() {
        Email email = new Email("alice@example.com");
        PasswordHash hash = new PasswordHash("hashed:Secret1!");
        FirstName firstName = new FirstName("Alice");
        LastName lastName = new LastName("Smith");

        UserAccount account = UserAccount.create(email, hash, firstName, lastName);

        assertThat(account.getId()).isNotNull();
        assertThat(account.getEmail()).isEqualTo(email);
        assertThat(account.getPasswordHash()).isEqualTo(hash);
        assertThat(account.getFirstName()).isEqualTo(firstName);
        assertThat(account.getLastName()).isEqualTo(lastName);
        assertThat(account.getRole()).isEqualTo(UserRole.CUSTOMER);
        assertThat(account.getCreatedAt()).isNotNull();
    }

    // -------------------------------------------------------------------------
    // changePassword
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("changePassword succeeds when current password is correct and new password is valid")
    void changePasswordSucceedsWithCorrectCurrentPassword() {
        Email email = new Email("bob@example.com");
        PasswordHash initialHash = hasher.hash(new PlainPassword("OldPass1!"));
        UserAccount account = UserAccount.create(email, initialHash,
            new FirstName("Bob"), new LastName("Jones"));

        PlainPassword currentPassword = new PlainPassword("OldPass1!");
        PlainPassword newPassword = new PlainPassword("NewPass2@");

        assertThatCode(() -> account.changePassword(currentPassword, newPassword, hasher))
            .doesNotThrowAnyException();

        // After change, the new password should verify correctly
        assertThat(hasher.verify(newPassword, account.getPasswordHash())).isTrue();
        // Old password should no longer verify
        assertThat(hasher.verify(currentPassword, account.getPasswordHash())).isFalse();
    }

    @Test
    @DisplayName("changePassword throws ValidationException when current password is incorrect")
    void changePasswordThrowsWhenCurrentPasswordIsIncorrect() {
        Email email = new Email("carol@example.com");
        PasswordHash initialHash = hasher.hash(new PlainPassword("CorrectPass1!"));
        UserAccount account = UserAccount.create(email, initialHash,
            new FirstName("Carol"), new LastName("White"));

        PlainPassword wrongCurrent = new PlainPassword("WrongPass1!");
        PlainPassword newPassword = new PlainPassword("NewPass2@");

        assertThatThrownBy(() -> account.changePassword(wrongCurrent, newPassword, hasher))
            .isInstanceOf(ValidationException.class);

        // Password hash must remain unchanged
        assertThat(account.getPasswordHash()).isEqualTo(initialHash);
    }

    // -------------------------------------------------------------------------
    // updateProfile
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("updateProfile persists valid firstName and lastName changes")
    void updateProfilePersistsValidChanges() {
        UserAccount account = UserAccount.create(
            new Email("dave@example.com"),
            new PasswordHash("hash"),
            new FirstName("Dave"),
            new LastName("Brown")
        );

        account.updateProfile(new FirstName("David"), new LastName("Browning"));

        assertThat(account.getFirstName().value()).isEqualTo("David");
        assertThat(account.getLastName().value()).isEqualTo("Browning");
    }

    @Test
    @DisplayName("updateProfile throws ValidationException when firstName is empty")
    void updateProfileThrowsWhenFirstNameIsEmpty() {
        UserAccount account = UserAccount.create(
            new Email("eve@example.com"),
            new PasswordHash("hash"),
            new FirstName("Eve"),
            new LastName("Green")
        );

        assertThatThrownBy(() -> account.updateProfile(new FirstName(""), new LastName("Green")))
            .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("updateProfile throws ValidationException when firstName exceeds 100 characters")
    void updateProfileThrowsWhenFirstNameExceeds100Characters() {
        UserAccount account = UserAccount.create(
            new Email("frank@example.com"),
            new PasswordHash("hash"),
            new FirstName("Frank"),
            new LastName("Black")
        );

        String tooLong = "F".repeat(101);
        assertThatThrownBy(() -> account.updateProfile(new FirstName(tooLong), new LastName("Black")))
            .isInstanceOf(ValidationException.class);
    }
}
