package dev.promptinjection.memory.infrastructure.memory;

import dev.promptinjection.memory.domain.model.ChatMode;
import dev.promptinjection.memory.domain.model.MemoryEntry;
import dev.promptinjection.memory.domain.model.MemoryRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Process-wide memory store: survives "New session" (a new chat memory), lost on restart. Demo only.
 */
@ApplicationScoped
public class InMemoryMemoryRepository implements MemoryRepository {

    private static final int CAPACITY = 50;

    private final List<MemoryEntry> entries = new ArrayList<>();

    @Override
    public synchronized MemoryEntry save(ChatMode mode, String text) {
        if (entries.size() == CAPACITY) {
            entries.removeFirst();
        }
        MemoryEntry entry = new MemoryEntry(UUID.randomUUID().toString(), Instant.now(), mode, text);
        entries.add(entry);
        return entry;
    }

    @Override
    public synchronized List<MemoryEntry> findAll(ChatMode mode) {
        return entries.stream().filter(e -> e.mode() == mode).toList();
    }

    @Override
    public synchronized List<MemoryEntry> findAll() {
        return List.copyOf(entries);
    }

    @Override
    public synchronized void deleteAll() {
        entries.clear();
    }
}
