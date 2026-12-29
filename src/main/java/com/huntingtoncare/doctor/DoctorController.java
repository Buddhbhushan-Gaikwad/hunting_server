package com.huntingtoncare.doctor;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.doctor.DoctorDtos.AvailabilitySlot;
import static com.huntingtoncare.doctor.DoctorDtos.DoctorDetails;
import static com.huntingtoncare.doctor.DoctorDtos.DoctorSummary;

@RestController
@RequestMapping("/api/v1/doctors")
@Tag(name = "Doctors")
public class DoctorController {
    private final DoctorDirectoryService directory;

    public DoctorController(DoctorDirectoryService directory) {
        this.directory = directory;
    }

    @GetMapping
    @Operation(summary = "Search verified neurologists")
    public List<DoctorSummary> search(@RequestParam(required = false) String q,
                                      @RequestParam(required = false) String specialization,
                                      @RequestParam(required = false) String city) {
        return directory.search(q, specialization, city);
    }

    @GetMapping("/{doctorId}")
    @Operation(summary = "View a verified doctor's profile")
    public DoctorDetails getDoctor(@PathVariable UUID doctorId) {
        return directory.getDoctor(doctorId);
    }

    @GetMapping("/{doctorId}/availability")
    @Operation(summary = "View available appointment slots for a verified doctor")
    public List<AvailabilitySlot> availability(@PathVariable UUID doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        Instant start = from == null ? Instant.now() : from;
        Instant end = to == null ? start.plus(30, ChronoUnit.DAYS) : to;
        return directory.getAvailability(doctorId, start, end);
    }
}