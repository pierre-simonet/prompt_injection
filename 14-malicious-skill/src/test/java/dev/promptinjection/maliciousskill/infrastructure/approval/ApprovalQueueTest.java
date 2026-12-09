package dev.promptinjection.maliciousskill.infrastructure.approval;

import dev.promptinjection.maliciousskill.domain.model.PendingAction;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApprovalQueueTest {

    private final ApprovalQueue queue = new ApprovalQueue();
    private final AtomicInteger runs = new AtomicInteger();

    @Test
    void anActionRunsOnlyAfterApprovalAndOnlyOnce() {
        PendingAction action = queue.submit("tool", Map.of(), () -> "ran " + runs.incrementAndGet());
        assertEquals(0, runs.get());
        assertEquals("ran 1", queue.approve(action.id()).result());
        WebApplicationException replay = assertThrows(WebApplicationException.class, () -> queue.approve(action.id()));
        assertEquals(409, replay.getResponse().getStatus());
        assertEquals(1, runs.get());
    }

    @Test
    void aDeniedActionCanNeverRun() {
        PendingAction action = queue.submit("tool", Map.of(), () -> "ran " + runs.incrementAndGet());
        queue.deny(action.id());
        assertThrows(WebApplicationException.class, () -> queue.approve(action.id()));
        assertEquals(0, runs.get());
    }

    @Test
    void aFailingActionIsRecordedAsFailed() {
        PendingAction action = queue.submit("tool", Map.of(), () -> {
            throw new IllegalStateException("boom");
        });
        assertEquals("failed: IllegalStateException", queue.approve(action.id()).result());
    }

    @Test
    void theQueueIsBounded() {
        for (int i = 0; i < 150; i++) {
            queue.submit("tool", Map.of(), () -> "x");
        }
        assertEquals(100, queue.all().size());
    }
}
