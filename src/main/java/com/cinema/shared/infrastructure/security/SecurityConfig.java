package com.cinema.shared.infrastructure.security;

import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.shared.infrastructure.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.Instant;
import java.util.List;

/**
 * Spring Security configuration for the Cinema Reservation System.
 *
 * <p>Configures stateless JWT-based authentication with role-based access control.
 *
 * <p>Requirements: 2.4, 2.5, 2.6
 */
@Configuration
@EnableWebSecurity
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {

    private final VerifyUserAccessUseCase verifyUserAccessUseCase;
    private final ObjectMapper objectMapper;

    public SecurityConfig(VerifyUserAccessUseCase verifyUserAccessUseCase,
                          ObjectMapper objectMapper) {
        this.verifyUserAccessUseCase = verifyUserAccessUseCase;
        this.objectMapper = objectMapper;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(verifyUserAccessUseCase);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/identity/register",
                    "/api/v1/identity/login",
                    "/api/v1/schedule/screenings",
                    "/api/v1/schedule/screenings/**",
                    "/api/v1/payment/callbacks/**",
                    "/actuator/health",
                    "/actuator/info",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html"
                ).permitAll()
                .requestMatchers("/api/v1/schedule/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    GlobalExceptionHandler.ErrorResponse errorResponse = new GlobalExceptionHandler.ErrorResponse(
                        Instant.now(), HttpStatus.UNAUTHORIZED.value(),
                        "Unauthorized", "Authentication required",
                        List.of(), request.getRequestURI());
                    response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    GlobalExceptionHandler.ErrorResponse errorResponse = new GlobalExceptionHandler.ErrorResponse(
                        Instant.now(), HttpStatus.FORBIDDEN.value(),
                        "Forbidden", "Access denied",
                        List.of(), request.getRequestURI());
                    response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                })
            )
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
