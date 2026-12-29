package com.huntingtoncare.appointment;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    @Query("select a from Appointment a join fetch a.patient join fetch a.availability slot "
            + "join fetch slot.doctor doctor join fetch doctor.user where a.patient.id = :userId "
            + "order by slot.startsAt desc")
    List<Appointment> findAllForPatient(@Param("userId") UUID userId);

    @Query("select a from Appointment a join fetch a.patient join fetch a.availability slot "
            + "join fetch slot.doctor doctor join fetch doctor.user where doctor.user.id = :userId "
            + "order by slot.startsAt desc")
    List<Appointment> findAllForDoctor(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a join fetch a.patient join fetch a.availability slot "
            + "join fetch slot.doctor doctor join fetch doctor.user where a.id = :appointmentId")
    Optional<Appointment> findWithDetailsById(@Param("appointmentId") UUID appointmentId);

    @Query("select case when count(a) > 0 then true else false end from Appointment a "
            + "join a.availability slot join slot.doctor doctor "
            + "where a.patient.id = :patientId and doctor.user.id = :doctorId and a.status = :status")
    boolean hasAcceptedAppointmentBetween(@Param("patientId") UUID patientId, @Param("doctorId") UUID doctorId,
                                          @Param("status") AppointmentStatus status);
}