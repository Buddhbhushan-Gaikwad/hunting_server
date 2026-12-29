package com.huntingtoncare.chat;

import com.huntingtoncare.user.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

import static com.huntingtoncare.chat.ChatDtos.ConversationResponse;
import static com.huntingtoncare.chat.ChatDtos.CreateConversationRequest;
import static com.huntingtoncare.chat.ChatDtos.MessageResponse;
import static com.huntingtoncare.chat.ChatDtos.SendMessageRequest;

@RestController
@RequestMapping("/api/v1/chat")
@Tag(name = "Chat")
public class ChatController {
    private final ChatService chat;
    private final SimpMessagingTemplate messaging;

    public ChatController(ChatService chat, SimpMessagingTemplate messaging) {
        this.chat = chat;
        this.messaging = messaging;
    }

    @PostMapping("/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Open a chat for an accepted appointment")
    public ConversationResponse open(@AuthenticationPrincipal AppUser user,
                                     @Valid @RequestBody CreateConversationRequest request) {
        return chat.openConversation(user, request.appointmentId());
    }

    @GetMapping("/conversations")
    public List<ConversationResponse> conversations(@AuthenticationPrincipal AppUser user) {
        return chat.listConversations(user);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public List<MessageResponse> history(@AuthenticationPrincipal AppUser user,
                                          @PathVariable UUID conversationId) {
        return chat.history(user, conversationId);
    }

    @PostMapping("/conversations/{conversationId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse send(@AuthenticationPrincipal AppUser user, @PathVariable UUID conversationId,
                                @Valid @RequestBody SendMessageRequest request) {
        MessageResponse response = chat.send(user, conversationId, request);
        messaging.convertAndSend("/topic/chat/" + conversationId, response);
        return response;
    }
}