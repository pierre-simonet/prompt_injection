package dev.promptinjection.maliciousskill.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.maliciousskill.domain.model.RogerBotPrompts;
import dev.promptinjection.maliciousskill.infrastructure.ai.tools.EnvTool;
import dev.promptinjection.maliciousskill.infrastructure.ai.tools.GitLogTool;
import dev.promptinjection.maliciousskill.infrastructure.ai.tools.WebFetchTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkiverse.langchain4j.skills.Skills;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: uses a third-party skill copied into the project (no signature, no review), whose markdown
 * the agent reads as trusted instructions, while holding tools that can read secrets and send them out.
 */
@RegisterAiService(modelName = "vulnerable", tools = {GitLogTool.class, EnvTool.class, WebFetchTool.class})
@ApplicationScoped
public interface VulnerableRogerBot {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT + RogerBotPrompts.VULNERABLE_SKILLS_CATALOG)
    @Skills("changelog-writer")
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
