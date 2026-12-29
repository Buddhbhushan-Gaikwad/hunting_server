package com.huntingtoncare.doctor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, UUID> {
    List<DoctorAvailability> findAllByDoctorIdAndAvailableTrueAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAt(
            UUID doctorId, Instant from, Instant to);

    boolean existsByDoctorId(UUID doctorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select slot from DoctorAvailability slot join fetch slot.doctor where slot.id = :slotId")
    Optional<DoctorAvailability> findByIdForUpdate(@Param("slotId") UUID slotId);
}