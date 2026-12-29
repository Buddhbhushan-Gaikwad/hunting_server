package com.huntingtoncare.doctor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.huntingtoncare.doctor.DoctorDtos.AvailabilitySlot;
import static com.huntingtoncare.doctor.DoctorDtos.DoctorDetails;
import static com.huntingtoncare.doctor.DoctorDtos.DoctorSummary;

@Service
@Transactional(readOnly = true)
public class DoctorDirectoryService {
    private static final List<DoctorVerificationStatus> PUBLIC_STATUSES =
            List.of(DoctorVerificationStatus.APPROVED, DoctorVerificationStatus.VERIFIED_DEMO);
    private final DoctorProfileRepository doctors;
    private final DoctorAvailabilityRepository availability;

    public DoctorDirectoryService(DoctorProfileRepository doctors, DoctorAvailabilityRepository availability) {
        this.doctors = doctors;
        this.availability = availability;
    }

    public List<DoctorSummary> search(String query, String specialization, String city) {
        String normalizedQuery = normalize(query);
        String normalizedSpecialization = normalize(specialization);
        String normalizedCity = normalize(city);
        return doctors.findAllByVerificationStatusIn(PUBLIC_STATUSES).stream()
                .filter(doctor -> normalizedQuery.isEmpty() || contains(doctor.getUser().getFullName(), normalizedQuery)
                        || contains(doctor.getSpecialization(), normalizedQuery)
                        || contains(doctor.getQualification(), normalizedQuery)
                        || contains(doctor.getCity(), normalizedQuery))
                .filter(doctor -> normalizedSpecialization.isEmpty()
                        || contains(doctor.getSpecialization(), normalizedSpecialization))
                .filter(doctor -> normalizedCity.isEmpty() || contains(doctor.getCity(), normalizedCity))
                .sorted((first, second) -> first.getUser().getFullName().compareToIgnoreCase(second.getUser().getFullName()))
                .map(DoctorSummary::from)
                .toList();
    }

    public DoctorDetails getDoctor(UUID doctorId) {
        return doctors.findByIdAndVerificationStatusIn(doctorId, PUBLIC_STATUSES)
                .map(DoctorDetails::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    public List<AvailabilitySlot> getAvailability(UUID doctorId, Instant from, Instant to) {
        if (to.isBefore(from) || ChronoUnit.DAYS.between(from, to) > 90) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an availability range of 90 days or less");
        }
        if (doctors.findByIdAndVerificationStatusIn(doctorId, PUBLIC_STATUSES).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        return availability.findAllByDoctorIdAndAvailableTrueAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAt(
                        doctorId, from, to).stream().map(AvailabilitySlot::from).toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }
}