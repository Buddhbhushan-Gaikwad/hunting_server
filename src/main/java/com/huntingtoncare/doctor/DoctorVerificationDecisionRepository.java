package com.huntingtoncare.doctor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DoctorVerificationDecisionRepository extends JpaRepository<DoctorVerificationDecision, UUID> { }