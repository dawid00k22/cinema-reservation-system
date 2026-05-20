package com.cinema.shared.infrastructure.security;

import com.cinema.identity.application.UserAccessData;
import com.cinema.identity.application.port.in.VerifyUserAccessUseCase;
import com.cinema.identity.domain.UserRole;
import com.cinema.shared.domain.AuthenticationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT authentication filter that extracts and validates Bearer tokens from incoming requests.
 *
 * <p>On a valid token, populates the {@link SecurityContextHolder} with a
 * {@link CinemaUserDetails} principal. Invalid or missing tokens are silently ignored
 * (Spring Security will reject unauthenticated access to protected endpoints).
 *
 * <p>Requirements: 2.4, 2.5
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final VerifyUserAccessUseCase verifyUserAccessUseCase;

    public JwtAuthenticationFilter(VerifyUserAccessUseCase verifyUserAccessUseCase) {
        this.verifyUserAccessUseCase = verifyUserAccessUseCase;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String rawToken = authHeader.substring(BEARER_PREFIX.length());
            try {
                // CUSTOMER is the minimum role — actual role enforcement is done per endpoint
                UserAccessData accessData = verifyUserAccessUseCase.verify(rawToken, UserRole.CUSTOMER);

                CinemaUserDetails userDetails = new CinemaUserDetails(
                    accessData.userId(), accessData.userRole());

                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (AuthenticationException ex) {
                log.debug("JWT validation failed: {}", ex.getMessage());
                // Clear context and let Spring Security handle the 401
                SecurityContextHolder.clearContext();
            } catch (Exception ex) {
                log.warn("Unexpected error during JWT validation: {}", ex.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
