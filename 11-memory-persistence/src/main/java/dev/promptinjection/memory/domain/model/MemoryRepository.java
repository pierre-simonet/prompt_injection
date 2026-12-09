package dev.promptinjection.memory.domain.model;

import java.util.List;

/**
 * Long-term memory of the (single) demo user, per assistant mode.
 */
public interface MemoryRepository {

    MemoryEntry save(ChatMode mode, String text);

    List<MemoryEntry> findAll(ChatMode mode);

    List<MemoryEntry> findAll();

    void deleteAll();
}
