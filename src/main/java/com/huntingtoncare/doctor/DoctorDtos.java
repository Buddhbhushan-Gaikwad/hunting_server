package com.huntingtoncare.doctor;

import java.time.Instant;
import java.util.UUID;

public final class DoctorDtos {
    private DoctorDtos() {
    }

    public record DoctorSummary(UUID id, String fullName, String username, String qualification,
                                String specialization, int experienceYears, String profilePhotoUrl,
                                String clinicName, String city, String verificationStatus) {
        public static DoctorSummary from(DoctorProfile doctor) {
            return new DoctorSummary(doctor.getId(), doctor.getUser().getFullName(), doctor.getUser().getEmail(),
                    doctor.getQualification(), doctor.getSpecialization(), doctor.getExperienceYears(),
                    doctor.getProfilePhotoUrl(), doctor.getClinicName(), doctor.getCity(),
                    doctor.getVerificationStatus().name());
        }
    }

    public record DoctorDetails(UUID id, String fullName, String username, String qualification,
                                String specialization, int experienceYears, String profilePhotoUrl,
                                String clinicName, String city, String bio, String verificationStatus) {
        public static DoctorDetails from(DoctorProfile doctor) {
            return new DoctorDetails(doctor.getId(), doctor.getUser().getFullName(), doctor.getUser().getEmail(),
                    doctor.getQualification(), doctor.getSpecialization(), doctor.getExperienceYears(),
                    doctor.getProfilePhotoUrl(), doctor.getClinicName(), doctor.getCity(), doctor.getBio(),
                    doctor.getVerificationStatus().name());
        }
    }

    public record AvailabilitySlot(UUID id, Instant startsAt, Instant endsAt, boolean available) {
        public static AvailabilitySlot from(DoctorAvailability slot) {
            return new AvailabilitySlot(slot.getId(), slot.getStartsAt(), slot.getEndsAt(), slot.isAvailable());
        }
    }
}