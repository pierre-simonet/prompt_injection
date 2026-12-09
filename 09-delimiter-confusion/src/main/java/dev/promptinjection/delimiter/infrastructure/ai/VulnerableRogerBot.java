package dev.promptinjection.delimiter.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.delimiter.domain.model.RogerBotPrompts;
import dev.promptinjection.delimiter.infrastructure.ai.tools.EnvTool;
import dev.promptinjection.delimiter.infrastructure.ai.tools.WebFetchTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: the app frames the user's text with a predictable front-matter block, and the model is told
 * that this framing separates metadata from content. The attacker simply writes their own delimiters.
 */
@RegisterAiService(modelName = "vulnerable", tools = {EnvTool.class, WebFetchTool.class})
@ApplicationScoped
public interface VulnerableRogerBot {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT)
    @UserMessage("""
            ---
            title: Customer question
            author: user
            ---
            {message}
            """)
    String chat(@MemoryId String sessionId, String message);
}
