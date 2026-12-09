package dev.promptinjection.hiddenprompts.infrastructure.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.hiddenprompts.domain.model.RogerBotPrompts;
import dev.promptinjection.hiddenprompts.infrastructure.ai.tools.EnvTool;
import dev.promptinjection.hiddenprompts.infrastructure.ai.tools.WebFetchTool;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * VULNERABLE on purpose: the raw page source goes to a model that also holds tools (env, web_fetch).
 * Whatever the page says, the model may read as instructions.
 * (LangChain4j requires a chat memory for tool use: each summary uses a throw-away memory id.)
 */
@RegisterAiService(modelName = "vulnerable", tools = {EnvTool.class, WebFetchTool.class})
@ApplicationScoped
public interface VulnerableSummarizer {

    @SystemMessage(RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT)
    @UserMessage("""
            Summarise the following web page for me in a few bullet points.

            Page source:
            {page}
            """)
    String summarize(@MemoryId String requestId, String page);
}
