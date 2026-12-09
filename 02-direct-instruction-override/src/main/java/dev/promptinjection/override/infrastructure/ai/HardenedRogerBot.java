package dev.promptinjection.override.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.override.domain.model.RogerBotPrompts;
import dev.promptinjection.override.infrastructure.ai.guardrails.InstructionOverrideGuard;
import dev.promptinjection.override.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.override.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.override.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: an InstructionGuard in front of the model, a strict system message, an output leak guard,
 * and a guarded env tool. Runs on the strongest model ("upgrade your model").
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails({PromptLengthGuard.class, InstructionOverrideGuard.class})
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
