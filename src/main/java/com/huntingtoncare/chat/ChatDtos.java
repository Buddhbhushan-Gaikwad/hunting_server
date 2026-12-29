package com.huntingtoncare.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class ChatDtos {
    private ChatDtos() {
    }

    public record CreateConversationRequest(@NotNull UUID appointmentId) {
    }

    public record SendMessageRequest(@NotBlank @Size(max = 2000) String content) {
    }

    public record ConversationResponse(UUID id, UUID appointmentId, UUID patientId, String patientName,
                                       UUID doctorId, String doctorName, String specialization, Instant createdAt) {
        public static ConversationResponse from(ChatConversation conversation) {
            var appointment = conversation.getAppointment();
            var doctor = appointment.getAvailability().getDoctor();
            return new ConversationResponse(conversation.getId(), appointment.getId(),
                    conversation.getPatient().getId(), conversation.getPatient().getFullName(),
                    conversation.getDoctor().getId(), conversation.getDoctor().getFullName(),
                    doctor.getSpecialization(), conversation.getCreatedAt());
        }
    }

    public record MessageResponse(UUID id, UUID conversationId, UUID senderId, String senderName,
                                  String content, Instant sentAt) {
        public static MessageResponse from(ChatMessage message) {
            return new MessageResponse(message.getId(), message.getConversation().getId(),
                    message.getSender().getId(), message.getSender().getFullName(),
                    message.getContent(), message.getSentAt());
        }
    }
}