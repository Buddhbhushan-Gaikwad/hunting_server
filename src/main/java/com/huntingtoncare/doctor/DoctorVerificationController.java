package com.huntingtoncare.doctor;

import com.huntingtoncare.user.AppUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.doctor.DoctorVerificationDtos.*;

@RestController
@RequestMapping("/api/v1/doctor-verification")
public class DoctorVerificationController {
    private final DoctorVerificationService verification;

    public DoctorVerificationController(DoctorVerificationService verification) { this.verification = verification; }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthenticatedApplication apply(@Valid @RequestBody ApplicationRequest request) {
        return verification.apply(request);
    }

    @GetMapping("/me")
    public ApplicationStatus status(@AuthenticationPrincipal AppUser user) { return verification.status(user); }

    @GetMapping("/admin/applications")
    public List<ApplicationStatus> pending(@AuthenticationPrincipal AppUser admin) { return verification.pending(admin); }

    @PostMapping("/admin/applications/{doctorId}/decision")
    public ApplicationStatus decide(@AuthenticationPrincipal AppUser admin, @PathVariable UUID doctorId,
                                    @Valid @RequestBody DecisionRequest request) {
        return verification.decide(admin, doctorId, request);
    }
}