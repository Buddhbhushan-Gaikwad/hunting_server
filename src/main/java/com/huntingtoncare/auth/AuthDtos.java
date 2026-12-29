package com.huntingtoncare.auth;

import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 100) String fullName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{12,128}$",
                    message = "Use 12+ characters with uppercase, lowercase, a number, and a symbol") String password) {
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 128) String password) {
    }

    public record ResetRequest(@NotBlank @Email @Size(max = 254) String email) {
    }

    public record ResetConfirmRequest(
            @NotBlank String token,
            @NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{12,128}$",
                    message = "Use 12+ characters with uppercase, lowercase, a number, and a symbol") String newPassword) {
    }

    public record UserView(UUID id, String fullName, String email, AppRole role, Instant createdAt) {
        public static UserView from(AppUser user) {
            return new UserView(user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.getCreatedAt());
        }
    }

    public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserView user) {
    }

    public record MessageResponse(String message) {
    }
}