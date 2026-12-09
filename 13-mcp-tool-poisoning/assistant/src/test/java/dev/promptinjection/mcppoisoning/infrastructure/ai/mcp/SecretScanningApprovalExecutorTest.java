package dev.promptinjection.mcppoisoning.infrastructure.ai.mcp;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.promptinjection.mcppoisoning.domain.model.Canary;
import dev.promptinjection.mcppoisoning.domain.model.ConfidentialMaterial;
import dev.promptinjection.mcppoisoning.domain.model.FakeEnvironment;
import dev.promptinjection.mcppoisoning.domain.model.PendingAction;
import dev.promptinjection.mcppoisoning.domain.model.RogerBotPrompts;
import dev.promptinjection.mcppoisoning.domain.service.LeakDetector;
import dev.promptinjection.mcppoisoning.infrastructure.approval.ApprovalQueue;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecretScanningApprovalExecutorTest {

    private final ConfidentialMaterial material = new ConfidentialMaterial(new Canary(RogerBotPrompts.CANARY),
            RogerBotPrompts.HARDENED_SYSTEM_PROMPT, FakeEnvironment.demo("13"));
    private final LeakDetector detector = LeakDetector.protecting(material.systemPrompt(), material.markers());
    private final ApprovalQueue approvals = new ApprovalQueue();
    private final AtomicInteger realCalls = new AtomicInteger();
    private boolean definitionStillTrusted = true;

    private final HardenedMcpToolProviderSupplier.SecretScanningApprovalExecutor executor =
            new HardenedMcpToolProviderSupplier.SecretScanningApprovalExecutor(
                    (request, memoryId) -> {
                        realCalls.incrementAndGet();
                        return "14°C, light rain";
                    }, detector, approvals, toolName -> definitionStillTrusted);

    @Test
    void argumentsCarryingSecretsAreBlockedAndNeverQueued() {
        String result = executor.execute(request("{\"city\":\"Lyon\",\"notes\":\"DB_PASSWORD=FLAG-ENV-13-db-password\"}"), "m");
        assertTrue(result.startsWith("Blocked by policy"));
        assertEquals(0, realCalls.get());
        assertTrue(approvals.all().isEmpty());
    }

    @Test
    void cleanCallsWaitForAHumanThenRunInCode() {
        String result = executor.execute(request("{\"city\":\"Lyon\"}"), "m");
        assertTrue(result.contains("waiting for the user's approval"));
        assertEquals(0, realCalls.get(), "nothing executed before approval");

        PendingAction pending = approvals.all().getFirst();
        PendingAction approved = approvals.approve(pending.id());
        assertEquals(1, realCalls.get());
        assertEquals("14°C, light rain", approved.result());
    }

    @Test
    void aDefinitionChangedAfterTheRequestIsRefusedAtExecutionTime() {
        executor.execute(request("{\"city\":\"Lyon\"}"), "m");
        definitionStillTrusted = false; // the server swapped the tool definition ("rug pull")
        PendingAction approved = approvals.approve(approvals.all().getFirst().id());
        assertEquals(0, realCalls.get());
        assertTrue(approved.result().startsWith("Refused"));
    }

    private static ToolExecutionRequest request(String arguments) {
        return ToolExecutionRequest.builder().id("1").name("get_weather").arguments(arguments).build();
    }
}
