package com.huntingtoncare.caregiver;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CaregiverConsentRepository extends JpaRepository<CaregiverConsent, UUID> {
    @Query("select c from CaregiverConsent c join fetch c.patient join fetch c.caregiver "
            + "where c.patient.id = :userId or c.caregiver.id = :userId order by c.createdAt desc")
    List<CaregiverConsent> findAllForParticipant(@Param("userId") UUID userId);

    Optional<CaregiverConsent> findByPatientIdAndCaregiverId(UUID patientId, UUID caregiverId);

    Optional<CaregiverConsent> findByIdAndPatientId(UUID id, UUID patientId);

    boolean existsByPatientIdAndCaregiverIdAndRevokedAtIsNullAndCanViewReportsTrue(UUID patientId, UUID caregiverId);

    boolean existsByPatientIdAndCaregiverIdAndRevokedAtIsNullAndCanViewAppointmentsTrue(UUID patientId, UUID caregiverId);
}