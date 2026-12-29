package com.huntingtoncare.consultation;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public final class ConsultationDtos {
    private ConsultationDtos() {
    }

    public record CreateConsultationRequest(@NotNull UUID appointmentId, @NotNull ConsultationMediaType mediaType) { }
    public record ConsultationDecisionRequest(@NotNull ConsultationStatus decision) { }
    public record ConsultationResponse(UUID id, UUID appointmentId, UUID doctorId, String doctorName,
                                       UUID patientId, String patientName, ConsultationMediaType mediaType,
                                       ConsultationStatus status, boolean demoMode, Instant createdAt) {
        public static ConsultationResponse from(ConsultationRequest request) {
            var appointment = request.getAppointment();
            var doctor = appointment.getAvailability().getDoctor();
            return new ConsultationResponse(request.getId(), appointment.getId(), doctor.getId(),
                    doctor.getUser().getFullName(), appointment.getPatient().getId(),
                    appointment.getPatient().getFullName(), request.getMediaType(), request.getStatus(),
                    request.isDemoMode(), request.getCreatedAt());
        }
    }
    public record JoinResponse(boolean demoMode, String status, String message, String roomUrl) { }
}