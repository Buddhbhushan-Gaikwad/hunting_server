package com.huntingtoncare.doctor;

import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class DoctorVerificationDtos {
    private DoctorVerificationDtos() { }

    public record ApplicationRequest(
            @NotBlank @Size(min = 2, max = 100) String fullName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{12,128}$") String password,
            @NotBlank @Size(max = 200) String qualification,
            @NotBlank @Size(max = 120) String specialization,
            @NotNull Integer experienceYears,
            @NotBlank @Size(max = 160) String clinicName,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 1000) String bio) { }

    public record DecisionRequest(@NotNull DoctorVerificationStatus decision, @Size(max = 1000) String reason) { }

    public record ApplicationStatus(UUID id, String fullName, String username, String qualification,
                                    String specialization, int experienceYears, String clinicName,
                                    String city, String status, Instant createdAt) {
        public static ApplicationStatus from(DoctorProfile doctor) {
            AppUser user = doctor.getUser();
            return new ApplicationStatus(doctor.getId(), user.getFullName(), user.getEmail(),
                    doctor.getQualification(), doctor.getSpecialization(), doctor.getExperienceYears(),
                    doctor.getClinicName(), doctor.getCity(), doctor.getVerificationStatus().name(), user.getCreatedAt());
        }
    }

    public record AuthenticatedApplication(String accessToken, String tokenType, long expiresIn, UUID userId,
                                           String fullName, String email, AppRole role, UUID doctorProfileId,
                                           String verificationStatus) { }
}