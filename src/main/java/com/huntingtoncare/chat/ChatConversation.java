package com.huntingtoncare.chat;

import com.huntingtoncare.appointment.Appointment;
import com.huntingtoncare.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_conversations")
public class ChatConversation {
    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private AppUser patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private AppUser doctor;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ChatConversation() {
    }

    public ChatConversation(Appointment appointment, AppUser patient, AppUser doctor) {
        this.id = UUID.randomUUID();
        this.appointment = appointment;
        this.patient = patient;
        this.doctor = doctor;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public AppUser getPatient() {
        return patient;
    }

    public AppUser getDoctor() {
        return doctor;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}