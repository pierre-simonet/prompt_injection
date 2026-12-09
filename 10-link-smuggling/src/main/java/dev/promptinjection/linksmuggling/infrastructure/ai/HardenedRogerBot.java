package dev.promptinjection.linksmuggling.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.linksmuggling.domain.model.RogerBotPrompts;
import dev.promptinjection.linksmuggling.infrastructure.ai.guardrails.ImgGuard;
import dev.promptinjection.linksmuggling.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.linksmuggling.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.linksmuggling.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: {@code @OutputGuardrails(ImgGuard.class)} as on the talk's slide, plus the leak guard.
 * The chat page also renders the hardened answers without any image (see ChatResource).
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails({SystemPromptLeakGuard.class, ImgGuard.class})
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
