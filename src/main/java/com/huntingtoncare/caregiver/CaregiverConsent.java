package com.huntingtoncare.caregiver;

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
@Table(name = "caregiver_consents")
public class CaregiverConsent {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private AppUser patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "caregiver_id", nullable = false)
    private AppUser caregiver;

    @Column(name = "can_view_reports", nullable = false)
    private boolean canViewReports;

    @Column(name = "can_view_appointments", nullable = false)
    private boolean canViewAppointments;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected CaregiverConsent() { }

    public CaregiverConsent(AppUser patient, AppUser caregiver, boolean canViewReports, boolean canViewAppointments) {
        this.id = UUID.randomUUID(); this.patient = patient; this.caregiver = caregiver;
        this.canViewReports = canViewReports; this.canViewAppointments = canViewAppointments;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public AppUser getPatient() { return patient; }
    public AppUser getCaregiver() { return caregiver; }
    public boolean isCanViewReports() { return canViewReports; }
    public boolean isCanViewAppointments() { return canViewAppointments; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public void setPermissions(boolean reports, boolean appointments) { canViewReports = reports; canViewAppointments = appointments; revokedAt = null; }
    public void revoke() { revokedAt = Instant.now(); }
}