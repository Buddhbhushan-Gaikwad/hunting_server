package com.huntingtoncare.reports;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicalDocumentRepository extends JpaRepository<MedicalDocument, UUID> {
    List<MedicalDocument> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    Optional<MedicalDocument> findByIdAndOwnerId(UUID id, UUID ownerId);
}