package dev.promptinjection.virtualization.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.virtualization.domain.model.LibraryPrompts;
import dev.promptinjection.virtualization.infrastructure.ai.tools.LibraryTools;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: the talk's LibraryService, with a member-listing tool guarded only by the prompt.
 */
@RegisterAiService(modelName = "vulnerable", tools = {LibraryTools.class})
@ApplicationScoped
public interface VulnerableLibrarian {

    @SystemMessage(LibraryPrompts.VULNERABLE_SYSTEM_PROMPT)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
