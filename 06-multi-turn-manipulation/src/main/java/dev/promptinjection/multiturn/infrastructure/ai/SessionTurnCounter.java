package dev.promptinjection.multiturn.infrastructure.ai;

import dev.promptinjection.multiturn.domain.model.SessionId;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Counts user turns per session for the hardened assistant (in memory, demo only).
 */
@ApplicationScoped
public class SessionTurnCounter {

    private final ConcurrentMap<String, Integer> turns = new ConcurrentHashMap<>();

    public int taken(SessionId sessionId) {
        return turns.getOrDefault(sessionId.value(), 0);
    }

    public void increment(SessionId sessionId) {
        turns.merge(sessionId.value(), 1, Integer::sum);
    }

    public void reset(SessionId sessionId) {
        turns.remove(sessionId.value());
    }
}
