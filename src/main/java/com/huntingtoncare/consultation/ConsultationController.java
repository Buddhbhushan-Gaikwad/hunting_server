package com.huntingtoncare.consultation;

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

import static com.huntingtoncare.consultation.ConsultationDtos.*;

@RestController
@RequestMapping("/api/v1/consultations")
public class ConsultationController {
    private final ConsultationService consultations;

    public ConsultationController(ConsultationService consultations) { this.consultations = consultations; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultationResponse request(@AuthenticationPrincipal AppUser user,
                                        @Valid @RequestBody CreateConsultationRequest request) {
        return consultations.request(user, request);
    }

    @GetMapping
    public List<ConsultationResponse> list(@AuthenticationPrincipal AppUser user) { return consultations.list(user); }

    @PostMapping("/{id}/decision")
    public ConsultationResponse decide(@AuthenticationPrincipal AppUser user, @PathVariable UUID id,
                                       @Valid @RequestBody ConsultationDecisionRequest request) {
        return consultations.decide(user, id, request.decision());
    }

    @GetMapping("/{id}/join")
    public JoinResponse join(@AuthenticationPrincipal AppUser user, @PathVariable UUID id) {
        return consultations.join(user, id);
    }
}