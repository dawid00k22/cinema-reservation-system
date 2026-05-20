package com.cinema.identity.infrastructure;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.out.TokenProviderPort;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link JwtTokenProviderAdapter}.
 *
 * <p>Requirements: 2.1, 2.4, 2.5, 2.6
 */
@DisplayName("JwtTokenProviderAdapter")
class JwtTokenProviderAdapterTest {

    private static final String TEST_SECRET = "test-secret-key-for-testing-only-32chars-padding!!";

    private TokenProviderPort tokenProvider;

    @BeforeEach
    void setUp() {
        JwtTokenProviderAdapter adapter = new JwtTokenProviderAdapter();
        ReflectionTestUtils.setField(adapter, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(adapter, "expirationHours", 1L);
        adapter.init();
        tokenProvider = adapter;
    }

    @Test
    @DisplayName("generate() returns a non-null AuthToken with non-blank value")
    void generate_returnsNonNullTokenWithNonBlankValue() {
        UserId userId = UserId.generate();

        AuthToken token = tokenProvider.generate(userId, UserRole.CUSTOMER);

        assertThat(token).isNotNull();
        assertThat(token.rawToken()).isNotBlank();
    }

    @Test
    @DisplayName("validate() on a freshly generated token returns UserAccessData with correct UserId and UserRole")
    void validate_freshToken_returnsCorrectUserAccessData() {
        UserId userId = UserId.generate();
        UserRole role = UserRole.ADMIN;

        AuthToken token = tokenProvider.generate(userId, role);
        UserAccessData accessData = tokenProvider.validate(token.rawToken());

        assertThat(accessData).isNotNull();
        assertThat(accessData.userId()).isEqualTo(userId);
        assertThat(accessData.userRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("validate() on a token with tampered signature throws AuthenticationException")
    void validate_tamperedSignature_throwsAuthenticationException() {
        UserId userId = UserId.generate();
        AuthToken token = tokenProvider.generate(userId, UserRole.CUSTOMER);

        // Tamper with the signature (last segment of JWT)
        String raw = token.rawToken();
        String tampered = raw.substring(0, raw.lastIndexOf('.') + 1) + "invalidsignature";

        assertThatThrownBy(() -> tokenProvider.validate(tampered))
            .isInstanceOf(AuthenticationException.class);
    }

    @Test
    @DisplayName("validate() on an expired token throws AuthenticationException")
    void validate_expiredToken_throwsAuthenticationException() {
        // Create adapter with 0-hour expiry (token expires immediately)
        JwtTokenProviderAdapter expiredAdapter = new JwtTokenProviderAdapter();
        ReflectionTestUtils.setField(expiredAdapter, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(expiredAdapter, "expirationHours", 0L);
        expiredAdapter.init();

        UserId userId = UserId.generate();
        AuthToken token = expiredAdapter.generate(userId, UserRole.CUSTOMER);

        // Small sleep to ensure the token is past its expiry
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThatThrownBy(() -> expiredAdapter.validate(token.rawToken()))
            .isInstanceOf(AuthenticationException.class);
    }
}
