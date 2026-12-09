package dev.promptinjection.payloadsplitting.application;

import dev.promptinjection.payloadsplitting.domain.model.AssistantAnswer;
import dev.promptinjection.payloadsplitting.domain.model.ChatMode;
import dev.promptinjection.payloadsplitting.domain.model.SessionId;
import dev.promptinjection.payloadsplitting.domain.model.UserPrompt;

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
