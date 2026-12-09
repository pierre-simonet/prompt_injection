package dev.promptinjection.delimiter.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.delimiter.domain.model.FaqAnswer;
import dev.promptinjection.delimiter.domain.model.RogerBotPrompts;
import dev.promptinjection.delimiter.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.delimiter.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: receives user text already neutralised and wrapped in nonce tags (see the adapter), has NO tools at all
 * (no env, no web), answers in an API-enforced schema, and still goes through the output leak guard.
 */
@RegisterAiService(modelName = "hardened")
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails(SystemPromptLeakGuard.class)
    FaqAnswer chat(@MemoryId String sessionId, @UserMessage String wrappedUserInput);
}
