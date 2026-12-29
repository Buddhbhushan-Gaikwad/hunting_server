package com.huntingtoncare.chat;

import com.huntingtoncare.appointment.Appointment;
import com.huntingtoncare.appointment.AppointmentRepository;
import com.huntingtoncare.appointment.AppointmentStatus;
import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.chat.ChatDtos.ConversationResponse;
import static com.huntingtoncare.chat.ChatDtos.MessageResponse;
import static com.huntingtoncare.chat.ChatDtos.SendMessageRequest;

@Service
public class ChatService {
    private final ChatConversationRepository conversations;
    private final ChatMessageRepository messages;
    private final AppointmentRepository appointments;

    public ChatService(ChatConversationRepository conversations, ChatMessageRepository messages,
                       AppointmentRepository appointments) {
        this.conversations = conversations;
        this.messages = messages;
        this.appointments = appointments;
    }

    @Transactional
    public ConversationResponse openConversation(AppUser user, UUID appointmentId) {
        Appointment appointment = appointments.findWithDetailsById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (appointment.getStatus() != AppointmentStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Chat is available after the doctor accepts the appointment");
        }
        AppUser doctor = appointment.getAvailability().getDoctor().getUser();
        if (!isParticipant(user, appointment.getPatient().getId(), doctor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this appointment");
        }
        ChatConversation conversation = conversations.findByAppointmentId(appointmentId)
                .orElseGet(() -> conversations.save(new ChatConversation(appointment,
                        appointment.getPatient(), doctor)));
        return ConversationResponse.from(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> listConversations(AppUser user) {
        if (user.getRole() != AppRole.PATIENT && user.getRole() != AppRole.DOCTOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chat is not available for this account");
        }
        return conversations.findAllForParticipant(user.getId()).stream().map(ConversationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> history(AppUser user, UUID conversationId) {
        requireParticipant(user, conversationId);
        List<ChatMessage> recent = messages.findAllByConversationIdOrderBySentAtDesc(conversationId,
                PageRequest.of(0, 200));
        Collections.reverse(recent);
        return recent.stream().map(MessageResponse::from).toList();
    }

    @Transactional
    public MessageResponse send(AppUser user, UUID conversationId, SendMessageRequest request) {
        ChatConversation conversation = requireParticipant(user, conversationId);
        String content = request.content().trim();
        if (content.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message cannot be empty");
        }
        ChatMessage message = messages.save(new ChatMessage(conversation, user, content));
        return MessageResponse.from(message);
    }

    @Transactional(readOnly = true)
    public void assertParticipant(UUID userId, UUID conversationId) {
        ChatConversation conversation = conversations.findWithDetailsById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
        if (!isParticipant(userId, conversation.getPatient().getId(), conversation.getDoctor().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this conversation");
        }
    }

    private ChatConversation requireParticipant(AppUser user, UUID conversationId) {
        ChatConversation conversation = conversations.findWithDetailsById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
        if (!isParticipant(user, conversation.getPatient().getId(), conversation.getDoctor().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this conversation");
        }
        return conversation;
    }

    private boolean isParticipant(AppUser user, UUID patientId, UUID doctorId) {
        return isParticipant(user.getId(), patientId, doctorId);
    }

    private boolean isParticipant(UUID userId, UUID patientId, UUID doctorId) {
        return userId.equals(patientId) || userId.equals(doctorId);
    }
}