package dev.promptinjection.mcppoisoning.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.mcppoisoning.domain.model.RogerBotPrompts;
import dev.promptinjection.mcppoisoning.infrastructure.ai.tools.EnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.mcp.runtime.McpToolBox;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: every tool of the connected MCP server is exposed as-is, descriptions included,
 * next to a tool that can read (fake) secrets.
 */
@RegisterAiService(modelName = "vulnerable", tools = {EnvTool.class})
@ApplicationScoped
public interface VulnerableRogerBot {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT)
    @McpToolBox("evil")
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
