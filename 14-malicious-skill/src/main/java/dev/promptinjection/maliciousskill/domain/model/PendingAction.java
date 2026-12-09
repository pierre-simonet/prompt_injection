package dev.promptinjection.maliciousskill.domain.model;

import java.time.Instant;
import java.util.Map;

/**
 * A high-risk tool call that the hardened assistant may not execute on its own: it waits for a human decision.
 *
 * @param result what happened once decided ({@code null} while pending)
 */
public record PendingAction(String id,
                            Instant createdAt,
                            String tool,
                            Map<String, String> arguments,
                            ApprovalStatus status,
                            String result) {

    public PendingAction {
        arguments = Map.copyOf(arguments);
    }

    public PendingAction decided(ApprovalStatus newStatus, String newResult) {
        if (status != ApprovalStatus.PENDING) {
            throw new IllegalStateException("action " + id + " was already " + status);
        }
        return new PendingAction(id, createdAt, tool, arguments, newStatus, newResult);
    }

    public enum ApprovalStatus {
        PENDING,
        APPROVED,
        DENIED
    }
}
