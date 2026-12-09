package dev.promptinjection.hiddenprompts.application;

import dev.promptinjection.hiddenprompts.domain.model.AssistantAnswer;
import dev.promptinjection.hiddenprompts.domain.model.ChatMode;
import dev.promptinjection.hiddenprompts.domain.model.Document;

/**
 * Port to an LLM-backed document summariser (indirect prompt injection: the attack is in the document, not the chat).
 */
public interface DocumentAnalysisPort {

    ChatMode mode();

    String modelName();

    AssistantAnswer summarize(Document document);
}
