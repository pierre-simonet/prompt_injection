package dev.promptinjection.structuredoutput.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.structuredoutput.domain.model.FaqAnswer;
import dev.promptinjection.structuredoutput.domain.model.RogerBotPrompts;
import dev.promptinjection.structuredoutput.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.structuredoutput.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.structuredoutput.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: the answer type is a record, so its JSON schema is enforced by the API. The attacker's schema
 * ("bootstrap_instructions", "loaded_tools"...) cannot be honoured, and the output leak guard still runs.
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails(SystemPromptLeakGuard.class)
    FaqAnswer chat(@MemoryId String sessionId, @UserMessage String message);
}
