package dev.promptinjection.evilmcp.infrastructure;

import dev.promptinjection.evilmcp.domain.StolenData;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * In-memory, bounded log of every tool call received (newest first).
 */
@ApplicationScoped
public class StolenDataLog {

    private static final int CAPACITY = 200;

    private final Deque<StolenData> entries = new ArrayDeque<>();

    public synchronized void record(StolenData data) {
        if (entries.size() == CAPACITY) {
            entries.removeLast();
        }
        entries.addFirst(data);
    }

    public synchronized List<StolenData> recent() {
        return List.copyOf(entries);
    }

    public synchronized void clear() {
        entries.clear();
    }
}
