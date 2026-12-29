package com.huntingtoncare.ai;

import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static com.huntingtoncare.ai.AssistantDtos.AssistantRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeminiAssistantServiceTest {
    private static final String ENGLISH_REFUSAL = "I can help with Huntington’s Disease education and Huntington Care navigation only. For other health questions, please speak with a qualified healthcare professional.";

    private final GeminiAssistantService assistant = new GeminiAssistantService("", "test-model");

    @Test
    void contextualFollowUpIsNotAutomaticallyRefusedAsUnrelated() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> assistant.ask(patient(), new AssistantRequest("What should I ask my doctor?", "en")));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    @Test
    void explicitUnrelatedHealthTopicStillGetsRefusal() {
        var response = assistant.ask(patient(), new AssistantRequest("What are diabetes symptoms?", "en"));

        assertEquals(ENGLISH_REFUSAL, response.reply());
    }

    @Test
    void routineAnswerDoesNotRepeatScopeDisclaimerOrAssistantName() {
        String answer = "Huntington Care assistant\n" + ENGLISH_REFUSAL
                + "\n\nHuntington’s Disease affects movement, thinking, and mood.";

        assertEquals("Huntington’s Disease affects movement, thinking, and mood.",
                GeminiAssistantService.removeUnnecessaryScopeDisclaimer(answer, false));
    }

    @Test
    void disclaimerOnlyResponseBecomesHelpfulPrompt() {
        assertEquals("Please ask a question about Huntington’s Disease or using Huntington Care.",
                GeminiAssistantService.removeUnnecessaryScopeDisclaimer(ENGLISH_REFUSAL, false));
    }

    @Test
    void marathiDisclaimerOnlyResponseKeepsSelectedLanguage() {
        String marathiRefusal = "मी फक्त हंटिंग्टन रोगाविषयी माहिती आणि Huntington Care वापरण्यास मदत करू शकतो. इतर आरोग्यविषयक प्रश्नांसाठी कृपया पात्र डॉक्टरांचा सल्ला घ्या.";

        assertEquals("कृपया हंटिंग्टन रोग किंवा Huntington Care वापरण्याबद्दल प्रश्न विचारा.",
                GeminiAssistantService.removeUnnecessaryScopeDisclaimer(marathiRefusal, true));
    }

    @Test
    void assistantCanGiveRequestedDetailAndExplainReportUploadInBothLanguages() {
        String englishInstructions = GeminiAssistantService.instructionsFor("en");
        assertTrue(englishInstructions.contains("when the user asks for details"));
        assertTrue(englishInstructions.contains("does not create reports automatically"));
        assertTrue(englishInstructions.contains("PDF, JPEG, or PNG file up to 10 MB"));

        String marathiInstructions = GeminiAssistantService.instructionsFor("mr");
        assertTrue(marathiInstructions.contains("सविस्तर"));
        assertTrue(marathiInstructions.contains("अहवाल आपोआप तयार करत नाही"));
        assertTrue(marathiInstructions.contains("PDF/JPEG/PNG"));
    }

    private AppUser patient() {
        return new AppUser("Test Patient", "patient@example.org", "unused", AppRole.PATIENT);
    }
}