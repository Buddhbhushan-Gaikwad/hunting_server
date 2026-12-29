package com.huntingtoncare.caregiver;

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

import static com.huntingtoncare.caregiver.CaregiverDtos.*;

@RestController
@RequestMapping("/api/v1/caregivers")
public class CaregiverConsentController {
    private final CaregiverConsentService caregivers;

    public CaregiverConsentController(CaregiverConsentService caregivers) { this.caregivers = caregivers; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(@Valid @RequestBody CaregiverRegistration request) { return caregivers.register(request); }

    @PostMapping("/links")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsentView grant(@AuthenticationPrincipal AppUser patient, @Valid @RequestBody GrantConsent request) {
        return caregivers.grant(patient, request);
    }

    @GetMapping("/links")
    public List<ConsentView> list(@AuthenticationPrincipal AppUser user) { return caregivers.list(user); }

    @PostMapping("/links/{id}/revoke")
    public Message revoke(@AuthenticationPrincipal AppUser patient, @PathVariable UUID id) { return caregivers.revoke(patient, id); }
}