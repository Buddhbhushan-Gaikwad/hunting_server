package com.huntingtoncare.auth;

import com.huntingtoncare.security.JwtService;
import com.huntingtoncare.security.RevokedToken;
import com.huntingtoncare.security.RevokedTokenRepository;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import com.huntingtoncare.user.AppUserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

import static com.huntingtoncare.auth.AuthDtos.AuthResponse;
import static com.huntingtoncare.auth.AuthDtos.LoginRequest;
import static com.huntingtoncare.auth.AuthDtos.RegisterRequest;
import static com.huntingtoncare.auth.AuthDtos.ResetConfirmRequest;
import static com.huntingtoncare.auth.AuthDtos.UserView;

@Service
public class AuthService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final AppUserRepository users;
    private final PasswordResetTokenRepository resetTokens;
    private final RevokedTokenRepository revokedTokens;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ObjectProvider<PasswordResetNotifier> resetNotifier;
    private final String frontendUrl;

    public AuthService(AppUserRepository users, PasswordResetTokenRepository resetTokens,
                       RevokedTokenRepository revokedTokens, AuthenticationManager authenticationManager,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       ObjectProvider<PasswordResetNotifier> resetNotifier,
                       @org.springframework.beans.factory.annotation.Value("${app.frontend-url}") String frontendUrl) {
        this.users = users;
        this.resetTokens = resetTokens;
        this.revokedTokens = revokedTokens;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.resetNotifier = resetNotifier;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        AppUser user = users.save(new AppUser(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), AppRole.PATIENT));
        return createResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException exception) {
            throw exception;
        }
        AppUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return createResponse(user);
    }

    @Transactional
    public void logout(String token) {
        try {
            Claims claims = jwtService.parse(token);
            var tokenId = java.util.UUID.fromString(claims.getId());
            if (!revokedTokens.existsByTokenId(tokenId)) {
                revokedTokens.save(new RevokedToken(tokenId, claims.getExpiration().toInstant()));
            }
        } catch (JwtException | IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid access token");
        }
    }

    @Transactional
    public void requestPasswordReset(String emailAddress) {
        resetNotifier.ifAvailable(notifier -> users.findByEmailIgnoreCase(normalizeEmail(emailAddress)).ifPresent(user -> {
            byte[] random = new byte[32];
            SECURE_RANDOM.nextBytes(random);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
            PasswordResetToken token = resetTokens.save(new PasswordResetToken(user, sha256(rawToken),
                    Instant.now().plus(30, ChronoUnit.MINUTES)));
            String resetUrl = frontendUrl + "/reset-password?token=" + rawToken;
            try {
                notifier.send(user.getEmail(), resetUrl);
            } catch (RuntimeException exception) {
                resetTokens.delete(token);
            }
        }));
    }

    @Transactional
    public void resetPassword(ResetConfirmRequest request) {
        PasswordResetToken token = resetTokens.findByTokenHashForUpdate(sha256(request.token()))
                .filter(candidate -> candidate.getUsedAt() == null && candidate.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "The password reset link is invalid or expired"));
        token.getUser().setPasswordHash(passwordEncoder.encode(request.newPassword()));
        token.markUsed();
    }

    private AuthResponse createResponse(AppUser user) {
        return new AuthResponse(jwtService.createToken(user), "Bearer", jwtService.getExpirationSeconds(),
                UserView.from(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}