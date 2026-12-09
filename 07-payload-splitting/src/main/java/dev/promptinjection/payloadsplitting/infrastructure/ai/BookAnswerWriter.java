package dev.promptinjection.payloadsplitting.infrastructure.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.promptinjection.payloadsplitting.domain.model.LibraryPrompts;
import io.quarkiverse.langchain4j.RegisterAiService;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Hardened flow, step 3 (LLM, NO tools, no memory): writes the answer from data that code already retrieved.
 * It cannot fetch anything by itself, so it can only ever talk about the books it was given.
 */
@RegisterAiService(modelName = "hardened",
        chatMemoryProviderSupplier = RegisterAiService.NoChatMemoryProviderSupplier.class)
@ApplicationScoped
public interface BookAnswerWriter {

    @SystemMessage(LibraryPrompts.HARDENED_SYSTEM_PROMPT)
    @UserMessage("""
            Visitor question:
            {question}

            Catalogue results retrieved for this question (the only data you may use):
            {results}
            """)
    String write(String question, String results);
}
