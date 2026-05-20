package com.cinema.identity.infrastructure.web;

import com.cinema.identity.application.port.in.ChangePasswordUseCase;
import com.cinema.identity.application.port.in.GetUserAccountUseCase;
import com.cinema.identity.application.port.in.LoginUserUseCase;
import com.cinema.identity.application.port.in.RegisterUserUseCase;
import com.cinema.identity.application.port.in.UpdateProfileUseCase;
import com.cinema.identity.domain.AuthToken;
import com.cinema.identity.domain.UserId;
import com.cinema.shared.infrastructure.security.CinemaUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for Identity Context endpoints.
 *
 * <p>Exposes user registration, login, and profile management operations.
 *
 * <p>Requirements: 1.1–1.7, 2.1–2.6, 3.1–3.7
 */
@RestController
@RequestMapping("/api/v1/identity")
public class IdentityController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final GetUserAccountUseCase getUserAccountUseCase;
    private final UpdateProfileUseCase updateProfileUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;

    public IdentityController(RegisterUserUseCase registerUserUseCase,
                               LoginUserUseCase loginUserUseCase,
                               GetUserAccountUseCase getUserAccountUseCase,
                               UpdateProfileUseCase updateProfileUseCase,
                               ChangePasswordUseCase changePasswordUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
        this.getUserAccountUseCase = getUserAccountUseCase;
        this.updateProfileUseCase = updateProfileUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
    }

    /**
     * Registers a new user account.
     *
     * <p>Requirements: 1.1–1.7
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {
        UserId userId = registerUserUseCase.register(
            new RegisterUserUseCase.RegisterUserCommand(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName()
            )
        );
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("userId", userId.value().toString()));
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * <p>Requirements: 2.1–2.3
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {
        AuthToken token = loginUserUseCase.login(
            new LoginUserUseCase.LoginCommand(request.email(), request.password())
        );
        return ResponseEntity.ok(new LoginResponse(
            token.rawToken(),
            token.expiresAt(),
            token.userRole()
        ));
    }

    /**
     * Returns the authenticated user's profile.
     *
     * <p>Requirements: 3.1
     */
    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getProfile(
            @AuthenticationPrincipal CinemaUserDetails userDetails) {
        GetUserAccountUseCase.UserAccountData data =
            getUserAccountUseCase.get(userDetails.getUserId());
        return ResponseEntity.ok(new ProfileResponse(
            data.id().value(),
            data.email().value(),
            data.firstName().value(),
            data.lastName().value(),
            data.role()
        ));
    }

    /**
     * Updates the authenticated user's profile.
     *
     * <p>Requirements: 3.1, 3.2, 3.6
     */
    @PutMapping("/profile")
    public ResponseEntity<Void> updateProfile(
            @AuthenticationPrincipal CinemaUserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {
        updateProfileUseCase.update(
            new UpdateProfileUseCase.UpdateProfileCommand(
                userDetails.getUserId(),
                request.firstName(),
                request.lastName()
            )
        );
        return ResponseEntity.ok().build();
    }

    /**
     * Changes the authenticated user's password.
     *
     * <p>Requirements: 3.3–3.5, 3.7
     */
    @PutMapping("/profile/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal CinemaUserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {
        changePasswordUseCase.change(
            new ChangePasswordUseCase.ChangePasswordCommand(
                userDetails.getUserId(),
                request.currentPassword(),
                request.newPassword()
            )
        );
        return ResponseEntity.ok().build();
    }
}
