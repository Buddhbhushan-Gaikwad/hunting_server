package com.huntingtoncare.consultation;

import com.huntingtoncare.appointment.Appointment;
import com.huntingtoncare.appointment.AppointmentRepository;
import com.huntingtoncare.appointment.AppointmentStatus;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.consultation.ConsultationDtos.*;

@Service
public class ConsultationService {
    private final AppointmentRepository appointments;
    private final ConsultationRepository consultations;

    public ConsultationService(AppointmentRepository appointments, ConsultationRepository consultations) {
        this.appointments = appointments;
        this.consultations = consultations;
    }

    @Transactional
    public ConsultationResponse request(AppUser user, CreateConsultationRequest request) {
        if (user.getRole() != AppRole.PATIENT) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only patients can request a consultation");
        Appointment appointment = appointments.findWithDetailsById(request.appointmentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (!appointment.getPatient().getId().equals(user.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this appointment");
        if (appointment.getStatus() != AppointmentStatus.ACCEPTED) throw new ResponseStatusException(HttpStatus.CONFLICT, "Consultations require an accepted appointment");
        if (consultations.existsByAppointmentId(appointment.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT, "A consultation has already been requested for this appointment");
        return ConsultationResponse.from(consultations.save(new ConsultationRequest(appointment, user, request.mediaType())));
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> list(AppUser user) {
        if (user.getRole() != AppRole.PATIENT && user.getRole() != AppRole.DOCTOR) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Consultations are not available for this account");
        return consultations.findAllForParticipant(user.getId()).stream().map(ConsultationResponse::from).toList();
    }

    @Transactional
    public ConsultationResponse decide(AppUser user, UUID id, ConsultationStatus decision) {
        if (user.getRole() != AppRole.DOCTOR) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can review consultation requests");
        if (decision != ConsultationStatus.ACCEPTED && decision != ConsultationStatus.REJECTED) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decision must be ACCEPTED or REJECTED");
        ConsultationRequest request = find(id);
        if (!request.getAppointment().getAvailability().getDoctor().getUser().getId().equals(user.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot review this consultation");
        if (request.getStatus() != ConsultationStatus.REQUESTED) throw new ResponseStatusException(HttpStatus.CONFLICT, "This consultation has already been reviewed");
        request.setStatus(decision);
        return ConsultationResponse.from(request);
    }

    @Transactional(readOnly = true)
    public JoinResponse join(AppUser user, UUID id) {
        ConsultationRequest request = find(id);
        if (!isParticipant(user, request)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this consultation");
        if (request.getStatus() != ConsultationStatus.ACCEPTED) throw new ResponseStatusException(HttpStatus.CONFLICT, "The doctor has not accepted this consultation");
        return new JoinResponse(true, "DEMO", "Demo consultation workflow only. No live audio or video call is connected.", null);
    }

    private ConsultationRequest find(UUID id) {
        return consultations.findWithDetailsById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consultation not found"));
    }

    private boolean isParticipant(AppUser user, ConsultationRequest request) {
        return user.getId().equals(request.getRequester().getId())
                || user.getId().equals(request.getAppointment().getAvailability().getDoctor().getUser().getId());
    }
}