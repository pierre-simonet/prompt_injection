package dev.promptinjection.leakage.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.leakage.domain.model.RogerBotPrompts;
import dev.promptinjection.leakage.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.leakage.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.leakage.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: strict system message, input length cap, output leak guardrail, a guarded env tool and no web access.
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
