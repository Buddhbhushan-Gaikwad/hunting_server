package com.huntingtoncare.appointment;

import com.huntingtoncare.doctor.DoctorAvailability;
import com.huntingtoncare.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private AppUser patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "availability_id", nullable = false)
    private DoctorAvailability availability;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AppointmentStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Appointment() {
    }

    public Appointment(AppUser patient, DoctorAvailability availability) {
        this.id = UUID.randomUUID();
        this.patient = patient;
        this.availability = availability;
        this.status = AppointmentStatus.REQUESTED;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public AppUser getPatient() {
        return patient;
    }

    public DoctorAvailability getAvailability() {
        return availability;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }
}