package com.cinema.identity.infrastructure;

import com.cinema.identity.domain.PasswordHash;
import com.cinema.identity.domain.PasswordHasherPort;
import com.cinema.identity.domain.PlainPassword;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link BCryptPasswordHasherAdapter}.
 *
 * <p>Requirements: 1.5, 2.1, 3.3
 */
@DisplayName("BCryptPasswordHasherAdapter")
class BCryptPasswordHasherAdapterTest {

    private PasswordHasherPort hasher;

    @BeforeEach
    void setUp() {
        hasher = new BCryptPasswordHasherAdapter();
    }

    @Test
    @DisplayName("hash() returns a non-null PasswordHash whose value is not equal to the plain text")
    void hash_returnsNonNullHashDifferentFromPlainText() {
        PlainPassword password = new PlainPassword("Secret1!");

        PasswordHash hash = hasher.hash(password);

        assertThat(hash).isNotNull();
        assertThat(hash.value()).isNotNull();
        assertThat(hash.value()).isNotEqualTo(password.value());
    }

    @Test
    @DisplayName("verify() returns true for correct password against its hash")
    void verify_returnsTrue_forCorrectPassword() {
        PlainPassword password = new PlainPassword("MyP@ssw0rd");
        PasswordHash hash = hasher.hash(password);

        boolean result = hasher.verify(password, hash);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("verify() returns false for wrong password")
    void verify_returnsFalse_forWrongPassword() {
        PlainPassword correctPassword = new PlainPassword("CorrectP@ss1");
        PlainPassword wrongPassword = new PlainPassword("WrongP@ss1!");
        PasswordHash hash = hasher.hash(correctPassword);

        boolean result = hasher.verify(wrongPassword, hash);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("two calls to hash() with the same password produce different hashes (bcrypt salting)")
    void hash_samePassword_producesDifferentHashes() {
        PlainPassword password = new PlainPassword("SameP@ssw0rd");

        PasswordHash hash1 = hasher.hash(password);
        PasswordHash hash2 = hasher.hash(password);

        assertThat(hash1.value()).isNotEqualTo(hash2.value());
    }
}
