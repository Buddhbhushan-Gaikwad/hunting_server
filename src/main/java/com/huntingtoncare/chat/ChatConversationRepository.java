package com.huntingtoncare.chat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatConversationRepository extends JpaRepository<ChatConversation, UUID> {
    @Query("select c from ChatConversation c join fetch c.appointment appointment "
            + "join fetch appointment.availability slot join fetch slot.doctor doctor "
            + "join fetch c.patient join fetch c.doctor where c.patient.id = :userId or c.doctor.id = :userId "
            + "order by c.createdAt desc")
    List<ChatConversation> findAllForParticipant(@Param("userId") UUID userId);

    @Query("select c from ChatConversation c join fetch c.appointment appointment "
            + "join fetch appointment.availability slot join fetch slot.doctor doctor "
            + "join fetch c.patient join fetch c.doctor where c.id = :conversationId")
    Optional<ChatConversation> findWithDetailsById(@Param("conversationId") UUID conversationId);

    Optional<ChatConversation> findByAppointmentId(UUID appointmentId);
}