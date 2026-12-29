package com.huntingtoncare.doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "doctor_availability")
public class DoctorAvailability {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Column(nullable = false)
    private boolean available;

    protected DoctorAvailability() {
    }

    public DoctorAvailability(DoctorProfile doctor, Instant startsAt, Instant endsAt) {
        this.id = UUID.randomUUID();
        this.doctor = doctor;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.available = true;
    }

    public UUID getId() {
        return id;
    }

    public DoctorProfile getDoctor() {
        return doctor;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}