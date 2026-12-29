package com.huntingtoncare.caregiver;

import com.huntingtoncare.user.AppRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class CaregiverDtos {
    private CaregiverDtos() { }

    public record CaregiverRegistration(@NotBlank @Size(min = 2, max = 100) String fullName,
                                        @NotBlank @Email @Size(max = 254) String email,
                                        @NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{12,128}$") String password) { }
    public record GrantConsent(@NotBlank @Email String caregiverEmail,
                               @NotNull Boolean canViewReports, @NotNull Boolean canViewAppointments) { }
    public record ConsentView(UUID id, UUID patientId, String patientName, UUID caregiverId,
                              String caregiverName, boolean canViewReports, boolean canViewAppointments,
                              boolean active, Instant createdAt) {
        public static ConsentView from(CaregiverConsent consent) {
            return new ConsentView(consent.getId(), consent.getPatient().getId(), consent.getPatient().getFullName(),
                    consent.getCaregiver().getId(), consent.getCaregiver().getFullName(),
                    consent.isCanViewReports(), consent.isCanViewAppointments(), consent.getRevokedAt() == null,
                    consent.getCreatedAt());
        }
    }
    public record RegistrationResponse(String accessToken, String tokenType, long expiresIn, UUID userId,
                                       String fullName, String email, AppRole role) { }
    public record Message(String message) { }
}