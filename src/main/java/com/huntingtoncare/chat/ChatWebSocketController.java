package com.huntingtoncare.chat;

import com.huntingtoncare.user.AppUser;
import jakarta.validation.Valid;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

import static com.huntingtoncare.chat.ChatDtos.MessageResponse;
import static com.huntingtoncare.chat.ChatDtos.SendMessageRequest;

@Controller
public class ChatWebSocketController {
    private final ChatService chat;
    private final SimpMessagingTemplate messaging;

    public ChatWebSocketController(ChatService chat, SimpMessagingTemplate messaging) {
        this.chat = chat;
        this.messaging = messaging;
    }

    @MessageMapping("/chat/{conversationId}")
    public void send(@DestinationVariable UUID conversationId, @Valid @Payload SendMessageRequest request,
                     Principal principal) {
        AppUser user = (AppUser) ((Authentication) principal).getPrincipal();
        MessageResponse response = chat.send(user, conversationId, request);
        messaging.convertAndSend("/topic/chat/" + conversationId, response);
    }
}