package com.huntingtoncare.appointment;

import com.huntingtoncare.user.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.appointment.AppointmentDtos.AppointmentDecisionRequest;
import static com.huntingtoncare.appointment.AppointmentDtos.AppointmentResponse;
import static com.huntingtoncare.appointment.AppointmentDtos.BookAppointmentRequest;

@RestController
@RequestMapping("/api/v1/appointments")
@Tag(name = "Appointments")
public class AppointmentController {
    private final AppointmentService appointments;

    public AppointmentController(AppointmentService appointments) {
        this.appointments = appointments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book an available verified-doctor time slot")
    public AppointmentResponse book(@AuthenticationPrincipal AppUser user,
                                    @Valid @RequestBody BookAppointmentRequest request) {
        return appointments.book(user, request);
    }

    @GetMapping
    @Operation(summary = "List appointments for the signed-in patient or doctor")
    public List<AppointmentResponse> list(@AuthenticationPrincipal AppUser user,
                                          @RequestParam(required = false) UUID patientId) {
        return appointments.listFor(user, patientId);
    }

    @PostMapping("/{appointmentId}/cancel")
    @Operation(summary = "Cancel an appointment owned by the signed-in patient")
    public AppointmentResponse cancel(@AuthenticationPrincipal AppUser user, @PathVariable UUID appointmentId) {
        return appointments.cancel(user, appointmentId);
    }

    @PostMapping("/{appointmentId}/decision")
    @Operation(summary = "Accept or reject a request as the assigned doctor")
    public AppointmentResponse decide(@AuthenticationPrincipal AppUser user, @PathVariable UUID appointmentId,
                                      @Valid @RequestBody AppointmentDecisionRequest request) {
        return appointments.decide(user, appointmentId, request.decision());
    }
}