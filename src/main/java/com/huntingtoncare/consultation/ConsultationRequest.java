package com.huntingtoncare.consultation;

import com.huntingtoncare.appointment.Appointment;
import com.huntingtoncare.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consultation_requests")
public class ConsultationRequest {
    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private AppUser requester;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 8)
    private ConsultationMediaType mediaType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ConsultationStatus status;

    @Column(name = "demo_mode", nullable = false)
    private boolean demoMode;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ConsultationRequest() {
    }

    public ConsultationRequest(Appointment appointment, AppUser requester, ConsultationMediaType mediaType) {
        this.id = UUID.randomUUID();
        this.appointment = appointment;
        this.requester = requester;
        this.mediaType = mediaType;
        this.status = ConsultationStatus.REQUESTED;
        this.demoMode = true;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Appointment getAppointment() { return appointment; }
    public AppUser getRequester() { return requester; }
    public ConsultationMediaType getMediaType() { return mediaType; }
    public ConsultationStatus getStatus() { return status; }
    public boolean isDemoMode() { return demoMode; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(ConsultationStatus status) { this.status = status; }
}