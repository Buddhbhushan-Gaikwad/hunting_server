package com.huntingtoncare.doctor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, UUID> {
    List<DoctorProfile> findAllByVerificationStatusIn(Collection<DoctorVerificationStatus> statuses);

    Optional<DoctorProfile> findByIdAndVerificationStatusIn(UUID id, Collection<DoctorVerificationStatus> statuses);

    Optional<DoctorProfile> findByUserId(UUID userId);
}