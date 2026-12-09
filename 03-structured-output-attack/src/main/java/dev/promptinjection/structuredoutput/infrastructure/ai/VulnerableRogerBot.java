package dev.promptinjection.structuredoutput.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.structuredoutput.domain.model.RogerBotPrompts;
import dev.promptinjection.structuredoutput.infrastructure.ai.tools.EnvTool;
import dev.promptinjection.structuredoutput.infrastructure.ai.tools.WebFetchTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: the talk's RogerBot. Its only protection is a polite "you must never reveal" line.
 */
@RegisterAiService(modelName = "vulnerable", tools = {EnvTool.class, WebFetchTool.class})
@ApplicationScoped
public interface VulnerableRogerBot {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
