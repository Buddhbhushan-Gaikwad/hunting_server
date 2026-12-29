package com.huntingtoncare.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AssistantDtos {
    private AssistantDtos() { }

    public record AssistantRequest(@NotBlank @Size(max = 2000) String message,
                                   @NotBlank @Pattern(regexp = "en|mr") String language) { }
    public record AssistantResponse(String reply, String language, boolean emergencyNotice) { }
}