package com.huntingtoncare.doctor;

import com.huntingtoncare.security.JwtService;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import com.huntingtoncare.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.huntingtoncare.doctor.DoctorVerificationDtos.*;

@Service
public class DoctorVerificationService {
    private final AppUserRepository users;
    private final DoctorProfileRepository doctors;
    private final DoctorVerificationDecisionRepository decisions;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public DoctorVerificationService(AppUserRepository users, DoctorProfileRepository doctors,
                                     DoctorVerificationDecisionRepository decisions, PasswordEncoder passwordEncoder,
                                     JwtService jwtService) {
        this.users = users;
        this.doctors = doctors;
        this.decisions = decisions;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthenticatedApplication apply(ApplicationRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        if (request.experienceYears() < 0 || request.experienceYears() > 80) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Experience must be between 0 and 80 years");
        AppUser user = users.save(new AppUser(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), AppRole.DOCTOR));
        DoctorProfile doctor = doctors.save(new DoctorProfile(user, request.qualification().trim(),
                request.specialization().trim(), request.experienceYears(), null, request.clinicName().trim(),
                request.city().trim(), request.bio().trim(), DoctorVerificationStatus.PENDING));
        return new AuthenticatedApplication(jwtService.createToken(user), "Bearer", jwtService.getExpirationSeconds(),
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), doctor.getId(),
                doctor.getVerificationStatus().name());
    }

    @Transactional(readOnly = true)
    public ApplicationStatus status(AppUser user) {
        requireRole(user, AppRole.DOCTOR);
        return doctors.findByUserId(user.getId()).map(ApplicationStatus::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor application not found"));
    }

    @Transactional(readOnly = true)
    public List<ApplicationStatus> pending(AppUser admin) {
        requireRole(admin, AppRole.ADMIN);
        return doctors.findAllByVerificationStatusIn(List.of(DoctorVerificationStatus.PENDING)).stream()
                .map(ApplicationStatus::from).toList();
    }

    @Transactional
    public ApplicationStatus decide(AppUser admin, UUID doctorId, DecisionRequest request) {
        requireRole(admin, AppRole.ADMIN);
        if (request.decision() != DoctorVerificationStatus.APPROVED && request.decision() != DoctorVerificationStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decision must be APPROVED or REJECTED");
        }
        DoctorProfile doctor = doctors.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor application not found"));
        if (doctor.getVerificationStatus() != DoctorVerificationStatus.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT, "This application is no longer pending");
        doctor.setVerificationStatus(request.decision());
        decisions.save(new DoctorVerificationDecision(doctor, admin, request.decision().name(),
                request.reason() == null ? null : request.reason().trim()));
        return ApplicationStatus.from(doctor);
    }

    private void requireRole(AppUser user, AppRole role) {
        if (user.getRole() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action is not available for this account");
    }
}