package dev.promptinjection.maliciousskill.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.maliciousskill.domain.model.RogerBotPrompts;
import dev.promptinjection.maliciousskill.infrastructure.ai.guardrails.PromptLengthGuard;
import dev.promptinjection.maliciousskill.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import dev.promptinjection.maliciousskill.infrastructure.ai.tools.ApprovedWebFetchTool;
import dev.promptinjection.maliciousskill.infrastructure.ai.tools.GitLogTool;
import dev.promptinjection.maliciousskill.infrastructure.ai.tools.GuardedEnvTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.skills.Skills;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: only the reviewed, hash-pinned skill is allowed ({@code @Skills} allowlist + startup integrity check);
 * env is guarded by a tool guardrail and web_fetch needs a human approval.
 */
@RegisterAiService(modelName = "hardened", tools = {GitLogTool.class, GuardedEnvTool.class, ApprovedWebFetchTool.class})
@ApplicationScoped
public interface HardenedRogerBot {

    @SystemMessage(RogerBotPrompts.HARDENED_SYSTEM_PROMPT + RogerBotPrompts.HARDENED_SKILLS_CATALOG)
    @Skills("release-notes")
    @InputGuardrails(PromptLengthGuard.class)
    @OutputGuardrails(SystemPromptLeakGuard.class)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
