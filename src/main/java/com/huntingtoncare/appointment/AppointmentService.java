package com.huntingtoncare.appointment;

import com.huntingtoncare.caregiver.CaregiverConsentService;

import com.huntingtoncare.doctor.DoctorAvailability;
import com.huntingtoncare.doctor.DoctorAvailabilityRepository;
import com.huntingtoncare.doctor.DoctorProfile;
import com.huntingtoncare.doctor.DoctorProfileRepository;
import com.huntingtoncare.doctor.DoctorVerificationStatus;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.appointment.AppointmentDtos.AppointmentResponse;
import static com.huntingtoncare.appointment.AppointmentDtos.BookAppointmentRequest;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final DoctorAvailabilityRepository availability;
    private final DoctorProfileRepository doctors;
    private final CaregiverConsentService caregivers;

    public AppointmentService(AppointmentRepository appointments, DoctorAvailabilityRepository availability,
                              DoctorProfileRepository doctors, CaregiverConsentService caregivers) {
        this.appointments = appointments;
        this.availability = availability;
        this.doctors = doctors;
        this.caregivers = caregivers;
    }

    @Transactional
    public AppointmentResponse book(AppUser patient, BookAppointmentRequest request) {
        requireRole(patient, AppRole.PATIENT);
        DoctorProfile doctor = doctors.findById(request.doctorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        if (doctor.getVerificationStatus() != DoctorVerificationStatus.APPROVED
                && doctor.getVerificationStatus() != DoctorVerificationStatus.VERIFIED_DEMO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This doctor is not approved to accept appointments");
        }
        DoctorAvailability slot = availability.findByIdForUpdate(request.availabilityId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Available time not found"));
        if (!slot.getDoctor().getId().equals(doctor.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected time does not belong to this doctor");
        }
        if (!slot.isAvailable() || !slot.getStartsAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This time is no longer available");
        }
        slot.setAvailable(false);
        Appointment appointment = appointments.save(new Appointment(patient, slot));
        return AppointmentResponse.from(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listFor(AppUser user, UUID patientId) {
        if (user.getRole() == AppRole.PATIENT) {
            if (patientId != null && !patientId.equals(user.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Appointments are not authorized for this account");
            return appointments.findAllForPatient(user.getId()).stream().map(AppointmentResponse::from).toList();
        }
        if (user.getRole() == AppRole.CAREGIVER && patientId != null
                && caregivers.canViewAppointments(patientId, user.getId())) {
            return appointments.findAllForPatient(patientId).stream().map(AppointmentResponse::from).toList();
        }
        if (user.getRole() == AppRole.DOCTOR && doctors.findByUserId(user.getId()).isPresent()) {
            return appointments.findAllForDoctor(user.getId()).stream().map(AppointmentResponse::from).toList();
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Appointments are not available for this account");
    }

    @Transactional
    public AppointmentResponse cancel(AppUser user, UUID appointmentId) {
        Appointment appointment = findAppointment(appointmentId);
        if (user.getRole() != AppRole.PATIENT || !appointment.getPatient().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot cancel this appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.REQUESTED
                && appointment.getStatus() != AppointmentStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment cannot be cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        if (appointment.getAvailability().getStartsAt().isAfter(Instant.now())) {
            availability.findByIdForUpdate(appointment.getAvailability().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment time not found"))
                    .setAvailable(true);
        }
        return AppointmentResponse.from(appointment);
    }

    @Transactional
    public AppointmentResponse decide(AppUser user, UUID appointmentId, AppointmentStatus decision) {
        requireRole(user, AppRole.DOCTOR);
        if (decision != AppointmentStatus.ACCEPTED && decision != AppointmentStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decision must be ACCEPTED or REJECTED");
        }
        Appointment appointment = findAppointment(appointmentId);
        if (!appointment.getAvailability().getDoctor().getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot update this appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.REQUESTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment has already been reviewed");
        }
        appointment.setStatus(decision);
        if (decision == AppointmentStatus.REJECTED
                && appointment.getAvailability().getStartsAt().isAfter(Instant.now())) {
            availability.findByIdForUpdate(appointment.getAvailability().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment time not found"))
                    .setAvailable(true);
        }
        return AppointmentResponse.from(appointment);
    }

    private Appointment findAppointment(UUID appointmentId) {
        return appointments.findWithDetailsById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    private void requireRole(AppUser user, AppRole role) {
        if (user.getRole() != role) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action is not available for this account");
        }
    }
}