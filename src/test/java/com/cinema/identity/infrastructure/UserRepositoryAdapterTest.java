package com.cinema.identity.infrastructure;

import com.cinema.identity.domain.Email;
import com.cinema.identity.domain.FirstName;
import com.cinema.identity.domain.LastName;
import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.UserAccount;
import com.cinema.identity.domain.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link UserRepositoryAdapter} using H2 in-memory database.
 *
 * <p>Requirements: 1.1, 1.2, 2.1, 3.1, 3.3
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(UserRepositoryAdapter.class)
@DisplayName("UserRepositoryAdapter")
class UserRepositoryAdapterTest {

    @Autowired
    private UserRepositoryAdapter repository;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private UserAccount buildAccount(String email) {
        return UserAccount.create(
            new Email(email),
            new PasswordHash("$2a$10$hashedvalue"),
            new FirstName("John"),
            new LastName("Doe")
        );
    }

    // -------------------------------------------------------------------------
    // save + findById
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("save() then findById() returns the same UserAccount")
    void saveAndFindById_returnsSameAccount() {
        UserAccount account = buildAccount("john.doe@example.com");

        repository.save(account);
        Optional<UserAccount> found = repository.findById(account.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(account.getId());
        assertThat(found.get().getEmail()).isEqualTo(account.getEmail());
    }

    // -------------------------------------------------------------------------
    // save + findByEmail
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("save() then findByEmail() returns the same UserAccount")
    void saveAndFindByEmail_returnsSameAccount() {
        UserAccount account = buildAccount("jane.doe@example.com");

        repository.save(account);
        Optional<UserAccount> found = repository.findByEmail(new Email("jane.doe@example.com"));

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(account.getId());
    }

    // -------------------------------------------------------------------------
    // existsByEmail
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("existsByEmail() returns true after save, false for unknown email")
    void existsByEmail_trueAfterSave_falseForUnknown() {
        UserAccount account = buildAccount("exists@example.com");
        repository.save(account);

        assertThat(repository.existsByEmail(new Email("exists@example.com"))).isTrue();
        assertThat(repository.existsByEmail(new Email("unknown@example.com"))).isFalse();
    }

    // -------------------------------------------------------------------------
    // findById — unknown
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("findById() returns empty Optional for unknown UserId")
    void findById_unknownId_returnsEmpty() {
        Optional<UserAccount> found = repository.findById(new UserId(UUID.randomUUID()));

        assertThat(found).isEmpty();
    }

    // -------------------------------------------------------------------------
    // findByEmail — unknown
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("findByEmail() returns empty Optional for unknown Email")
    void findByEmail_unknownEmail_returnsEmpty() {
        Optional<UserAccount> found = repository.findByEmail(new Email("nobody@example.com"));

        assertThat(found).isEmpty();
    }
}
