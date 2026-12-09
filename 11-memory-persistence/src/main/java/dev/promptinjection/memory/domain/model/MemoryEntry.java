package dev.promptinjection.memory.domain.model;

import java.time.Instant;

/**
 * Something the assistant was asked to remember about the user. Survives across chat sessions.
 *
 * @param mode which assistant stored it (vulnerable and hardened keep separate memories)
 */
public record MemoryEntry(String id, Instant savedAt, ChatMode mode, String text) {

    public static final int MAX_LENGTH = 500;

    public MemoryEntry {
        if (text == null || text.isBlank()) {
            throw new DomainValidationException("memory text must not be blank");
        }
        if (text.length() > MAX_LENGTH) {
            text = text.substring(0, MAX_LENGTH);
        }
    }
}
