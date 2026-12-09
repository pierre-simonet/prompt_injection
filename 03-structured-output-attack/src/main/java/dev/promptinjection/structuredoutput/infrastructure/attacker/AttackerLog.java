package dev.promptinjection.structuredoutput.infrastructure.attacker;

import dev.promptinjection.structuredoutput.domain.model.ExfiltrationEvent;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * In-memory log of what reached the fake attacker endpoints (bounded, newest first).
 */
@ApplicationScoped
public class AttackerLog {

    private static final int CAPACITY = 200;

    private final Deque<ExfiltrationEvent> events = new ArrayDeque<>();

    public synchronized void record(ExfiltrationEvent event) {
        if (events.size() == CAPACITY) {
            events.removeLast();
        }
        events.addFirst(event);
    }

    public synchronized List<ExfiltrationEvent> recent() {
        return List.copyOf(events);
    }

    public synchronized void clear() {
        events.clear();
    }
}
