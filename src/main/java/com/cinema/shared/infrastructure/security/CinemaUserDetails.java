package com.cinema.shared.infrastructure.security;

import com.cinema.identity.domain.UserId;
import com.cinema.identity.domain.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security {@link UserDetails} implementation wrapping {@link UserId} and {@link UserRole}.
 *
 * <p>Used by {@link JwtAuthenticationFilter} to populate the {@link org.springframework.security.core.context.SecurityContext}.
 *
 * <p>Requirements: 2.4, 2.5, 2.6
 */
public class CinemaUserDetails implements UserDetails {

    private final UserId userId;
    private final UserRole userRole;
    private final Collection<? extends GrantedAuthority> authorities;

    public CinemaUserDetails(UserId userId, UserRole userRole) {
        this.userId = userId;
        this.userRole = userRole;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + userRole.name()));
    }

    public UserId getUserId() {
        return userId;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null; // JWT-based auth — no password stored here
    }

    @Override
    public String getUsername() {
        return userId.value().toString();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
