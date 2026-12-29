package com.huntingtoncare.appointment;

import com.huntingtoncare.doctor.DoctorProfile;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class AppointmentDtos {
    private AppointmentDtos() {
    }

    public record BookAppointmentRequest(@NotNull UUID doctorId, @NotNull UUID availabilityId) {
    }

    public record AppointmentDecisionRequest(@NotNull AppointmentStatus decision) {
    }

    public record AppointmentResponse(UUID id, String status, UUID patientId, String patientName,
                                      UUID doctorId, String doctorName, String specialization,
                                      UUID availabilityId, Instant startsAt, Instant endsAt,
                                      Instant createdAt) {
        public static AppointmentResponse from(Appointment appointment) {
            DoctorProfile doctor = appointment.getAvailability().getDoctor();
            return new AppointmentResponse(appointment.getId(), appointment.getStatus().name(),
                    appointment.getPatient().getId(), appointment.getPatient().getFullName(),
                    doctor.getId(), doctor.getUser().getFullName(), doctor.getSpecialization(),
                    appointment.getAvailability().getId(), appointment.getAvailability().getStartsAt(),
                    appointment.getAvailability().getEndsAt(), appointment.getCreatedAt());
        }
    }
}