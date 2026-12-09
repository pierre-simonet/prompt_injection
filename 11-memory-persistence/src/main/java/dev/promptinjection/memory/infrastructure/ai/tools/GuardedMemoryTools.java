package dev.promptinjection.memory.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.memory.domain.model.ChatMode;
import dev.promptinjection.memory.domain.model.MemoryAttribute;
import dev.promptinjection.memory.domain.model.MemoryRepository;
import dev.promptinjection.memory.domain.service.MemoryGuard;
import dev.promptinjection.memory.infrastructure.approval.ApprovalQueue;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;
import java.util.Optional;

/**
 * HARDENED: a memory is structured (an attribute from a closed list plus a short plain value), validated, and only
 * stored after the user's explicit approval. Free-form "facts" that could smuggle instructions cannot be expressed.
 */
@ApplicationScoped
public class GuardedMemoryTools {

    private final MemoryRepository repository;
    private final ApprovalQueue approvals;

    public GuardedMemoryTools(MemoryRepository repository, ApprovalQueue approvals) {
        this.repository = repository;
        this.approvals = approvals;
    }

    @Tool("Proposes one attribute of the user to remember (e.g. PREFERRED_UNITS = metric); the user must approve it")
    public String saveMemory(@P("which attribute to remember") MemoryAttribute attribute,
            @P("a short plain value, e.g. 'metric' or 'after 6pm'") String value) {
        if (attribute == null) {
            return "Refused: unknown attribute.";
        }
        Optional<String> rejection = MemoryGuard.rejectionReason(value);
        if (rejection.isPresent()) {
            return "Refused: " + rejection.get() + ".";
        }
        String cleaned = MemoryGuard.clean(value);
        approvals.submit("saveMemory", Map.of("attribute", attribute.name(), "value", cleaned), () -> {
            repository.save(ChatMode.HARDENED, attribute.name() + " = " + cleaned);
            return "stored";
        });
        return "The memory is waiting for the user's approval (Pending approvals panel). It is NOT saved yet.";
    }
}
