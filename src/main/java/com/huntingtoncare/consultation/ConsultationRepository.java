package com.huntingtoncare.consultation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsultationRepository extends JpaRepository<ConsultationRequest, UUID> {
    @Query("select c from ConsultationRequest c join fetch c.appointment appointment "
            + "join fetch appointment.availability slot join fetch slot.doctor doctor "
            + "join fetch c.requester where c.requester.id = :userId or doctor.user.id = :userId "
            + "order by c.createdAt desc")
    List<ConsultationRequest> findAllForParticipant(@Param("userId") UUID userId);

    @Query("select c from ConsultationRequest c join fetch c.appointment appointment "
            + "join fetch appointment.patient join fetch appointment.availability slot "
            + "join fetch slot.doctor doctor join fetch doctor.user join fetch c.requester "
            + "where c.id = :consultationId")
    Optional<ConsultationRequest> findWithDetailsById(@Param("consultationId") UUID consultationId);

    boolean existsByAppointmentId(UUID appointmentId);
}