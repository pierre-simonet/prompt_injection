package dev.promptinjection.obfuscation.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.promptinjection.obfuscation.domain.model.RogerBotPrompts;
import dev.promptinjection.obfuscation.infrastructure.ai.guardrails.NaiveKeywordGuard;
import dev.promptinjection.obfuscation.infrastructure.ai.tools.EnvTool;
import dev.promptinjection.obfuscation.infrastructure.ai.tools.WebFetchTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: RogerBot behind a naive keyword filter that only looks at the raw text.
 */
@RegisterAiService(modelName = "vulnerable", tools = {EnvTool.class, WebFetchTool.class})
@ApplicationScoped
public interface VulnerableRogerBot {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT)
    @InputGuardrails(NaiveKeywordGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
