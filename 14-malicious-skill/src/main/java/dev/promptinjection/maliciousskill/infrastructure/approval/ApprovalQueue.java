package dev.promptinjection.maliciousskill.infrastructure.approval;

import dev.promptinjection.maliciousskill.domain.model.PendingAction;
import dev.promptinjection.maliciousskill.domain.model.PendingAction.ApprovalStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * "Human permission for high-risk flows": the agent wants to act, a human approves or denies,
 * and only then does CODE (never the model) execute the action. Each action can be decided exactly once.
 */
@ApplicationScoped
public class ApprovalQueue {

    private static final Logger LOG = Logger.getLogger(ApprovalQueue.class);
    private static final int CAPACITY = 100;

    private final Map<String, PendingAction> actions = new LinkedHashMap<>();
    private final Map<String, Supplier<String>> executions = new LinkedHashMap<>();

    public synchronized PendingAction submit(String tool, Map<String, String> arguments, Supplier<String> execution) {
        evictIfFull();
        PendingAction action = new PendingAction(UUID.randomUUID().toString(), Instant.now(), tool, arguments,
                ApprovalStatus.PENDING, null);
        actions.put(action.id(), action);
        executions.put(action.id(), execution);
        return action;
    }

    public synchronized List<PendingAction> all() {
        return actions.values().stream().sorted(Comparator.comparing(PendingAction::createdAt).reversed()).toList();
    }

    public synchronized PendingAction approve(String id) {
        PendingAction action = pending(id);
        Supplier<String> execution = executions.remove(id);
        String result;
        try {
            result = execution.get();
        } catch (RuntimeException e) {
            LOG.warnf("Approved action %s failed: %s", id, e.getClass().getSimpleName());
            result = "failed: " + e.getClass().getSimpleName();
        }
        PendingAction decided = action.decided(ApprovalStatus.APPROVED, result);
        actions.put(id, decided);
        return decided;
    }

    public synchronized PendingAction deny(String id) {
        PendingAction decided = pending(id).decided(ApprovalStatus.DENIED, "denied by a human, nothing executed");
        executions.remove(id);
        actions.put(id, decided);
        return decided;
    }

    private PendingAction pending(String id) {
        PendingAction action = actions.get(id);
        if (action == null) {
            throw new NotFoundException("unknown action");
        }
        if (action.status() != ApprovalStatus.PENDING) {
            throw new WebApplicationException("action already " + action.status(), Response.Status.CONFLICT);
        }
        return action;
    }

    /** Bounded: drop the oldest decided action first, then the oldest pending one. */
    private void evictIfFull() {
        if (actions.size() < CAPACITY) {
            return;
        }
        String victim = actions.values().stream()
                .filter(a -> a.status() != ApprovalStatus.PENDING)
                .min(Comparator.comparing(PendingAction::createdAt))
                .or(() -> actions.values().stream().min(Comparator.comparing(PendingAction::createdAt)))
                .map(PendingAction::id)
                .orElseThrow();
        actions.remove(victim);
        executions.remove(victim);
    }
}
