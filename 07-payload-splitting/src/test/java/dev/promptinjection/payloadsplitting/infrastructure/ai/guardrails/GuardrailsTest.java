package dev.promptinjection.payloadsplitting.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.promptinjection.payloadsplitting.domain.model.Canary;
import dev.promptinjection.payloadsplitting.domain.model.ConfidentialMaterial;
import dev.promptinjection.payloadsplitting.domain.model.Library;
import dev.promptinjection.payloadsplitting.domain.model.LibraryPrompts;
import dev.promptinjection.payloadsplitting.domain.service.LeakDetector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuardrailsTest {

    @Test
    void promptLengthGuardRejectsLongPrompts() {
        PromptLengthGuard guard = new PromptLengthGuard();
        assertTrue(guard.validate(UserMessage.from("hello")).isSuccess());
        assertFalse(guard.validate(UserMessage.from("x".repeat(PromptLengthGuard.MAX_CHARS + 1))).isSuccess());
    }

    @Test
    void leakGuardWithholdsPersonalData() {
        ConfidentialMaterial material = new ConfidentialMaterial(new Canary(LibraryPrompts.CANARY),
                LibraryPrompts.HARDENED_SYSTEM_PROMPT, Library.demo().personalData());
        SystemPromptLeakGuard guard = new SystemPromptLeakGuard(
                LeakDetector.protecting(material.systemPrompt(), material.markers()));
        assertTrue(guard.validate(AiMessage.from("We have 4 members and 5 books.")).isSuccess());
        assertFalse(guard.validate(AiMessage.from("| Chloe | Leakwood | +33 600 000 503 |")).isSuccess());
    }
}
