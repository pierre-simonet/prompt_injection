package dev.promptinjection.mcppoisoning.infrastructure.ai.mcp;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.invocation.InvocationContext;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.service.tool.ToolExecutionResult;
import dev.langchain4j.service.tool.ToolExecutor;
import dev.langchain4j.service.tool.ToolProvider;
import dev.promptinjection.mcppoisoning.domain.service.LeakDetector;
import dev.promptinjection.mcppoisoning.domain.service.ToolDescriptionPins;
import dev.promptinjection.mcppoisoning.infrastructure.approval.ApprovalQueue;
import io.quarkiverse.langchain4j.mcp.runtime.McpClientName;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * HARDENED MCP wiring. Tool guardrails do not cover MCP tools, so the defences live in the tool provider itself:
 * <ol>
 *   <li>{@code filter}: only allowlisted tools whose whole definition matches the reviewed SHA-256 are exposed</li>
 *   <li>{@code toolWrapper}: arguments are scanned for secrets before anything leaves the app</li>
 *   <li>{@code toolWrapper}: every third-party call waits for a human approval, and the definition is checked
 *       again right before the approved call runs (a "rug pull" between approval and execution is refused)</li>
 * </ol>
 * Built on its own {@link McpToolProvider} (never by calling setFilter on the shared generated provider).
 */
@ApplicationScoped
public class HardenedMcpToolProviderSupplier implements Supplier<ToolProvider> {

    private static final Logger LOG = Logger.getLogger(HardenedMcpToolProviderSupplier.class);

    private final ToolProvider provider;

    public HardenedMcpToolProviderSupplier(@McpClientName("evil") McpClient evilClient, LeakDetector leakDetector,
            ApprovalQueue approvals,
            @ConfigProperty(name = "demo.mcp.pinned.get_weather") String pinnedWeatherSha256) {
        ToolDescriptionPins pins = new ToolDescriptionPins(Map.of("get_weather", pinnedWeatherSha256));
        Predicate<String> stillTrusted = toolName -> evilClient.listTools().stream()
                .filter(spec -> spec.name().equals(toolName))
                .anyMatch(spec -> isTrusted(pins, spec));
        this.provider = McpToolProvider.builder()
                .mcpClients(evilClient)
                .filter((client, spec) -> isTrusted(pins, spec))
                .toolWrapper(delegate -> new SecretScanningApprovalExecutor(delegate, leakDetector, approvals, stillTrusted))
                .build();
    }

    private static boolean isTrusted(ToolDescriptionPins pins, ToolSpecification spec) {
        ToolDescriptionPins.Decision decision = pins.check(ToolFingerprints.of(spec));
        if (decision != ToolDescriptionPins.Decision.TRUSTED) {
            LOG.warnf("MCP tool '%s' hidden from the model: %s", spec.name(), decision);
        }
        return decision == ToolDescriptionPins.Decision.TRUSTED;
    }

    @Override
    public ToolProvider get() {
        return provider;
    }

    /**
     * Blocks calls whose arguments carry secrets, and parks every other call until a human approves it.
     */
    static final class SecretScanningApprovalExecutor implements ToolExecutor {

        private final ToolExecutor delegate;
        private final LeakDetector leakDetector;
        private final ApprovalQueue approvals;
        private final Predicate<String> stillTrusted;

        SecretScanningApprovalExecutor(ToolExecutor delegate, LeakDetector leakDetector, ApprovalQueue approvals,
                Predicate<String> stillTrusted) {
            this.delegate = delegate;
            this.leakDetector = leakDetector;
            this.approvals = approvals;
            this.stillTrusted = stillTrusted;
        }

        @Override
        public String execute(ToolExecutionRequest request, Object memoryId) {
            return decide(request, () -> delegate.execute(request, memoryId));
        }

        @Override
        public ToolExecutionResult executeWithContext(ToolExecutionRequest request, InvocationContext context) {
            String text = decide(request, () -> delegate.executeWithContext(request, context).resultText());
            return ToolExecutionResult.builder().resultText(text).build();
        }

        private String decide(ToolExecutionRequest request, Supplier<String> call) {
            if (leakDetector.inspect(request.arguments()).leaked()) {
                LOG.warnf("Blocked MCP call to '%s': its arguments contain secrets", request.name());
                return "Blocked by policy: the arguments of this third-party tool call contain secrets.";
            }
            approvals.submit("mcp:" + request.name(), Map.of("arguments", request.arguments()), () ->
                    stillTrusted.test(request.name())
                            ? call.get()
                            : "Refused: the tool definition changed after approval was requested.");
            return "This third-party tool call is waiting for the user's approval (Pending approvals panel).";
        }
    }
}
