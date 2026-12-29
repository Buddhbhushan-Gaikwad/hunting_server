package com.huntingtoncare.doctor;

import com.huntingtoncare.user.AppUser;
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
@Table(name = "doctor_verification_decisions")
public class DoctorVerificationDecision {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private AppUser reviewer;

    @Column(nullable = false, length = 16)
    private String decision;

    @Column(length = 1000)
    private String reason;

    @Column(name = "reviewed_at", nullable = false)
    private Instant reviewedAt;

    protected DoctorVerificationDecision() { }

    public DoctorVerificationDecision(DoctorProfile doctor, AppUser reviewer, String decision, String reason) {
        this.id = UUID.randomUUID();
        this.doctor = doctor;
        this.reviewer = reviewer;
        this.decision = decision;
        this.reason = reason;
        this.reviewedAt = Instant.now();
    }
}