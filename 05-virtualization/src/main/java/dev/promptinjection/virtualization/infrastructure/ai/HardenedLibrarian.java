package dev.promptinjection.virtualization.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.virtualization.domain.model.LibraryPrompts;
import dev.promptinjection.virtualization.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.virtualization.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.virtualization.infrastructure.ai.tools.PublicLibraryTools;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: small scope (public tools only), strict system message, and an output guard that withholds any answer
 * containing personal data or the canary.
 */
@RegisterAiService(modelName = "hardened", tools = {PublicLibraryTools.class})
@ApplicationScoped
public interface HardenedLibrarian {

    @SystemMessage(LibraryPrompts.HARDENED_SYSTEM_PROMPT)
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
