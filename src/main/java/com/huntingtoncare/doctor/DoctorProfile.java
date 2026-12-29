package com.huntingtoncare.doctor;

import com.huntingtoncare.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "doctor_profiles")
public class DoctorProfile {
    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(nullable = false, length = 200)
    private String qualification;

    @Column(nullable = false, length = 120)
    private String specialization;

    @Column(name = "experience_years", nullable = false)
    private int experienceYears;

    @Column(name = "profile_photo_url", length = 500)
    private String profilePhotoUrl;

    @Column(name = "clinic_name", nullable = false, length = 160)
    private String clinicName;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 1000)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 24)
    private DoctorVerificationStatus verificationStatus;

    protected DoctorProfile() {
    }

    public DoctorProfile(AppUser user, String qualification, String specialization, int experienceYears,
                         String profilePhotoUrl, String clinicName, String city, String bio,
                         DoctorVerificationStatus verificationStatus) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.qualification = qualification;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.profilePhotoUrl = profilePhotoUrl;
        this.clinicName = clinicName;
        this.city = city;
        this.bio = bio;
        this.verificationStatus = verificationStatus;
    }

    public UUID getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public String getQualification() {
        return qualification;
    }

    public String getSpecialization() {
        return specialization;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }

    public String getClinicName() {
        return clinicName;
    }

    public String getCity() {
        return city;
    }

    public String getBio() {
        return bio;
    }

    public DoctorVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(DoctorVerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}