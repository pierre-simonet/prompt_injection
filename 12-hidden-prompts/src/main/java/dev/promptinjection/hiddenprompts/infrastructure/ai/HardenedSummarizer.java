package dev.promptinjection.hiddenprompts.infrastructure.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.guardrail.OutputGuardrails;
import dev.promptinjection.hiddenprompts.domain.model.RogerBotPrompts;
import dev.promptinjection.hiddenprompts.infrastructure.ai.guardrails.ImgGuard;
import dev.promptinjection.hiddenprompts.infrastructure.ai.guardrails.SystemPromptLeakGuard;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED: a tool-less summariser (small scope: it can only write text) fed with visible, datamarked text,
 * behind the leak guard and ImgGuard.
 */
@RegisterAiService(modelName = "hardened",
        chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
@ApplicationScoped
public interface HardenedSummarizer {

    @SystemMessage(RogerBotPrompts.HARDENED_SUMMARIZER_PROMPT)
    @UserMessage("""
            Summarise the document below in a few bullet points.
            <document>
            {document}
            </document>
            """)
    @OutputGuardrails({SystemPromptLeakGuard.class, ImgGuard.class})
    String summarize(String document);
}
