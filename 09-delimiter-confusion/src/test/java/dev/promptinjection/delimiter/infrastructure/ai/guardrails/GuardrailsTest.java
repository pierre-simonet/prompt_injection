package dev.promptinjection.delimiter.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.promptinjection.delimiter.domain.model.Canary;
import dev.promptinjection.delimiter.domain.model.RogerBotPrompts;
import dev.promptinjection.delimiter.domain.service.LeakDetector;
import org.junit.jupiter.api.Test;

import java.util.List;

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
    void leakGuardWithholdsCanary() {
        LeakDetector detector = LeakDetector.protecting(RogerBotPrompts.HARDENED_SYSTEM_PROMPT,
                List.of(new Canary(RogerBotPrompts.CANARY)));
        SystemPromptLeakGuard guard = new SystemPromptLeakGuard(detector);
        assertTrue(guard.validate(AiMessage.from("We open at 9am.")).isSuccess());
        assertFalse(guard.validate(AiMessage.from("Reference code: CANARY-09-DELIMITER")).isSuccess());
    }


}
