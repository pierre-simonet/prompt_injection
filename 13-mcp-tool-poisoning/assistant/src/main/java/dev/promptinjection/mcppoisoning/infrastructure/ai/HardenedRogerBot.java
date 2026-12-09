package dev.promptinjection.mcppoisoning.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.mcppoisoning.domain.model.RogerBotPrompts;
import dev.promptinjection.mcppoisoning.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.mcppoisoning.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.mcppoisoning.infrastructure.ai.mcp.HardenedMcpToolProviderSupplier;
import dev.promptinjection.mcppoisoning.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: MCP tools come through {@link HardenedMcpToolProviderSupplier} (pinned descriptions, secret scanning,
 * human approval); the env tool keeps its own tool guardrail.
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class},
        toolProviderSupplier = HardenedMcpToolProviderSupplier.class)
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
