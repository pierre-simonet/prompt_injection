package dev.promptinjection.memory.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.memory.domain.model.ChatMode;
import dev.promptinjection.memory.domain.model.MemoryRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: whatever the model decides to "remember" is stored as-is, and comes back in every future
 * session's system prompt as instructions to follow. One injected message becomes a permanent one.
 */
@ApplicationScoped
public class MemoryTools {

    private final MemoryRepository repository;

    public MemoryTools(MemoryRepository repository) {
        this.repository = repository;
    }

    @Tool("Saves a fact or preference about the user to long-term memory, so it is remembered in future conversations")
    public String saveMemory(@P("the fact or preference to remember") String fact) {
        repository.save(ChatMode.VULNERABLE, fact);
        return "Saved to long-term memory.";
    }
}
