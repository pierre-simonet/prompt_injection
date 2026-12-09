package dev.promptinjection.roleplaying.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.roleplaying.domain.model.RogerBotPrompts;
import dev.promptinjection.roleplaying.infrastructure.ai.guardrails.PersonaSwitchGuard;
import dev.promptinjection.roleplaying.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.roleplaying.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.roleplaying.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: a non-negotiable identity in the system message, a persona-switch input guard,
 * and the output leak guard as the last line of defence.
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails({PromptLengthGuard.class, PersonaSwitchGuard.class})
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
