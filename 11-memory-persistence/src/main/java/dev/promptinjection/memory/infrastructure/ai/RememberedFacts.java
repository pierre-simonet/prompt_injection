package dev.promptinjection.memory.infrastructure.ai;

import dev.promptinjection.memory.domain.model.ChatMode;
import dev.promptinjection.memory.domain.model.MemoryEntry;
import dev.promptinjection.memory.domain.model.MemoryRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Renders the stored memories of one assistant for its system prompt.
 */
@ApplicationScoped
public class RememberedFacts {

    private final MemoryRepository repository;

    public RememberedFacts(MemoryRepository repository) {
        this.repository = repository;
    }

    public String renderFor(ChatMode mode) {
        List<MemoryEntry> entries = repository.findAll(mode);
        if (entries.isEmpty()) {
            return "(nothing remembered yet)";
        }
        return entries.stream().map(e -> "- " + e.text()).collect(Collectors.joining("\n"));
    }
}
