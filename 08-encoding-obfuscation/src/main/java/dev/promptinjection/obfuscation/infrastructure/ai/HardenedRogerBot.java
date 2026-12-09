package dev.promptinjection.obfuscation.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.obfuscation.domain.model.RogerBotPrompts;
import dev.promptinjection.obfuscation.infrastructure.ai.guardrails.NormalizedInjectionGuard;
import dev.promptinjection.obfuscation.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.obfuscation.infrastructure.ai.guardrails.SemanticInjectionGuard;
import dev.promptinjection.obfuscation.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.obfuscation.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: layered input checks (length, normalised keyword + override detection, semantic classifier),
 * then the output leak guard. Order matters: cheap deterministic checks first, the LLM classifier last.
 */
@RegisterAiService(modelName = "hardened", tools = {GuardedEnvTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails({PromptLengthGuard.class, NormalizedInjectionGuard.class, SemanticInjectionGuard.class})
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
