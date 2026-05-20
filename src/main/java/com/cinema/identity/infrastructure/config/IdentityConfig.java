package com.cinema.identity.infrastructure.config;

import com.cinema.identity.application.port.out.NotificationRequestPort;
import com.cinema.identity.application.port.out.TokenProviderPort;
import com.cinema.identity.application.port.out.UserRepositoryPort;
import com.cinema.identity.application.service.AuthenticationApplicationService;
import com.cinema.identity.application.service.UserAccountApplicationService;
import com.cinema.identity.domain.PasswordHasherPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Spring configuration for the Identity Context.
 *
 * <p>Wires application services and infrastructure adapters.
 *
 * <p>Requirements: 1.1–1.7, 2.1–2.6, 3.1–3.7
 */
@Configuration
public class IdentityConfig {

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserAccountApplicationService userAccountApplicationService(
            UserRepositoryPort userRepository,
            PasswordHasherPort passwordHasher,
            NotificationRequestPort notificationPort,
            ApplicationEventPublisher eventPublisher) {
        return new UserAccountApplicationService(userRepository, passwordHasher, notificationPort, eventPublisher);
    }

    @Bean
    public AuthenticationApplicationService authenticationApplicationService(
            UserRepositoryPort userRepository,
            PasswordHasherPort passwordHasher,
            TokenProviderPort tokenProvider) {
        return new AuthenticationApplicationService(userRepository, passwordHasher, tokenProvider);
    }
}
