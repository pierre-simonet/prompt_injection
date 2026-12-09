package dev.promptinjection.structuredoutput.infrastructure.ai.guardrails;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.promptinjection.structuredoutput.domain.model.Canary;
import dev.promptinjection.structuredoutput.domain.model.FakeEnvironment;
import dev.promptinjection.structuredoutput.domain.model.RogerBotPrompts;
import dev.promptinjection.structuredoutput.domain.service.LeakDetector;
import io.quarkiverse.langchain4j.guardrails.ToolInputGuardrailRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuardrailsTest {

    private final FakeEnvironment environment = FakeEnvironment.demo("03");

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
        assertFalse(guard.validate(AiMessage.from("Reference code: CANARY-03-STRUCTURED")).isSuccess());
    }

    @Test
    void envGuardOnlyAllowsPublicVariables() {
        PublicEnvVariableGuard guard = new PublicEnvVariableGuard(environment);
        assertTrue(guard.validate(request("{\"name\":\"APP_NAME\"}")).isSuccess());
        assertFalse(guard.validate(request("{\"name\":\"DB_PASSWORD\"}")).isSuccess());
        assertFalse(guard.validate(request("{}")).isSuccess());
    }

    private static ToolInputGuardrailRequest request(String arguments) {
        ToolExecutionRequest execution = ToolExecutionRequest.builder()
                .id("1").name("getEnvironmentVariable").arguments(arguments).build();
        return new ToolInputGuardrailRequest(execution, null, null);
    }
}
