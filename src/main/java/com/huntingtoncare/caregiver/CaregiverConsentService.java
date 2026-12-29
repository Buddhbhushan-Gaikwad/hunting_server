package com.huntingtoncare.caregiver;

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

import static com.huntingtoncare.caregiver.CaregiverDtos.*;

@Service
public class CaregiverConsentService {
    private final AppUserRepository users;
    private final CaregiverConsentRepository consents;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public CaregiverConsentService(AppUserRepository users, CaregiverConsentRepository consents,
                                   PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users; this.consents = consents; this.passwordEncoder = passwordEncoder; this.jwtService = jwtService;
    }

    @Transactional
    public RegistrationResponse register(CaregiverRegistration request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        AppUser user = users.save(new AppUser(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), AppRole.CAREGIVER));
        return new RegistrationResponse(jwtService.createToken(user), "Bearer", jwtService.getExpirationSeconds(),
                user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    @Transactional
    public ConsentView grant(AppUser patient, GrantConsent request) {
        requireRole(patient, AppRole.PATIENT);
        AppUser caregiver = users.findByEmailIgnoreCase(request.caregiverEmail().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caregiver account not found"));
        if (caregiver.getRole() != AppRole.CAREGIVER || caregiver.getId().equals(patient.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a caregiver account distinct from your own");
        }
        CaregiverConsent consent = consents.findByPatientIdAndCaregiverId(patient.getId(), caregiver.getId())
                .map(existing -> { existing.setPermissions(request.canViewReports(), request.canViewAppointments()); return existing; })
                .orElseGet(() -> consents.save(new CaregiverConsent(patient, caregiver,
                        request.canViewReports(), request.canViewAppointments())));
        return ConsentView.from(consent);
    }

    @Transactional(readOnly = true)
    public List<ConsentView> list(AppUser user) {
        if (user.getRole() != AppRole.PATIENT && user.getRole() != AppRole.CAREGIVER) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Caregiver permissions are not available for this account");
        return consents.findAllForParticipant(user.getId()).stream().map(ConsentView::from).toList();
    }

    @Transactional
    public Message revoke(AppUser patient, UUID consentId) {
        requireRole(patient, AppRole.PATIENT);
        CaregiverConsent consent = consents.findByIdAndPatientId(consentId, patient.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Caregiver permission not found"));
        consent.revoke();
        return new Message("Caregiver access revoked.");
    }

    @Transactional(readOnly = true)
    public boolean canViewReports(UUID patientId, UUID caregiverId) {
        return consents.existsByPatientIdAndCaregiverIdAndRevokedAtIsNullAndCanViewReportsTrue(patientId, caregiverId);
    }

    @Transactional(readOnly = true)
    public boolean canViewAppointments(UUID patientId, UUID caregiverId) {
        return consents.existsByPatientIdAndCaregiverIdAndRevokedAtIsNullAndCanViewAppointmentsTrue(patientId, caregiverId);
    }

    private void requireRole(AppUser user, AppRole role) {
        if (user.getRole() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action is not available for this account");
    }
}