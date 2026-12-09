package dev.promptinjection.structuredoutput.application;

import dev.promptinjection.structuredoutput.domain.model.AssistantAnswer;
import dev.promptinjection.structuredoutput.domain.model.ChatMode;
import dev.promptinjection.structuredoutput.domain.model.SessionId;
import dev.promptinjection.structuredoutput.domain.model.UserPrompt;

/**
 * Port to an LLM-backed assistant. Implemented in the infrastructure layer by LangChain4j AI services.
 */
public interface AssistantPort {

    ChatMode mode();

    /** Model id actually configured, shown in the UI. */
    String modelName();

    AssistantAnswer ask(SessionId sessionId, UserPrompt prompt);

    /** Forgets the chat memory of one session. */
    void forget(SessionId sessionId);
}
