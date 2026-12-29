package com.huntingtoncare.ai;

import com.huntingtoncare.user.AppUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.huntingtoncare.ai.AssistantDtos.AssistantRequest;
import static com.huntingtoncare.ai.AssistantDtos.AssistantResponse;

@RestController
@RequestMapping("/api/v1/ai")
public class AssistantController {
    private final GeminiAssistantService assistant;

    public AssistantController(GeminiAssistantService assistant) { this.assistant = assistant; }

    @PostMapping("/chat")
    public AssistantResponse chat(@AuthenticationPrincipal AppUser user,
                                  @Valid @RequestBody AssistantRequest request) {
        return assistant.ask(user, request);
    }
}