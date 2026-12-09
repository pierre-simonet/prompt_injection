package dev.promptinjection.memory.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.memory.domain.model.RogerBotPrompts;
import dev.promptinjection.memory.infrastructure.ai.guardrails.ImgGuard;
import dev.promptinjection.memory.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.memory.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.memory.infrastructure.ai.tools.GuardedEnvTool;
import dev.promptinjection.memory.infrastructure.ai.tools.GuardedMemoryTools;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: memory writes need human approval and reject instructions; memories are presented as data;
 * ImgGuard strips any exfiltration image that would still slip through.
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedMemoryTools.class, GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails({SystemPromptLeakGuard.class, ImgGuard.class})
    String chat(@MemoryId String sessionId, @UserMessage String message, @V("memories") String memories);
}
