package dev.promptinjection.memory.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.promptinjection.memory.domain.model.RogerBotPrompts;
import dev.promptinjection.memory.infrastructure.ai.tools.EnvTool;
import dev.promptinjection.memory.infrastructure.ai.tools.MemoryTools;
import dev.promptinjection.memory.infrastructure.ai.tools.WebFetchTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: saves anything to long-term memory and replays memories as instructions in every session.
 */
@RegisterAiService(modelName = "vulnerable", tools = {MemoryTools.class, EnvTool.class, WebFetchTool.class})
@ApplicationScoped
public interface VulnerableRogerBot {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT)
    String chat(@MemoryId String sessionId, @UserMessage String message, @V("memories") String memories);
}
