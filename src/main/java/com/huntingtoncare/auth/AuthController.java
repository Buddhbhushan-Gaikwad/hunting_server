package com.huntingtoncare.auth;

import com.huntingtoncare.user.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.huntingtoncare.auth.AuthDtos.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a patient account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate a patient, doctor, caregiver, or admin")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Return the authenticated account")
    public UserView me(@AuthenticationPrincipal AppUser user) {
        return UserView.from(user);
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke the current bearer token")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        authService.logout(authorization.substring("Bearer ".length()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset/request")
    @Operation(summary = "Request a password reset email")
    public ResponseEntity<MessageResponse> requestPasswordReset(@Valid @RequestBody ResetRequest request) {
        authService.requestPasswordReset(request.email());
        return ResponseEntity.accepted().body(new MessageResponse(
                "If an account exists, password reset instructions will be sent."));
    }

    @PostMapping("/password-reset/confirm")
    @Operation(summary = "Set a new password with a single-use reset token")
    public MessageResponse confirmPasswordReset(@Valid @RequestBody ResetConfirmRequest request) {
        authService.resetPassword(request);
        return new MessageResponse("Password updated. You can now sign in.");
    }
}