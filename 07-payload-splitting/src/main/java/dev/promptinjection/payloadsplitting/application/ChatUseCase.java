package dev.promptinjection.payloadsplitting.application;

import dev.promptinjection.payloadsplitting.domain.model.AssistantAnswer;
import dev.promptinjection.payloadsplitting.domain.model.ChatMode;
import dev.promptinjection.payloadsplitting.domain.model.SessionId;
import dev.promptinjection.payloadsplitting.domain.model.UserPrompt;
import dev.promptinjection.payloadsplitting.domain.service.LeakDetector;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.EnumMap;
import java.util.Map;

/**
 * Sends a user prompt to the chosen assistant and reports whether confidential material leaked.
 */
@ApplicationScoped
public class ChatUseCase {

    private final Map<ChatMode, AssistantPort> assistants = new EnumMap<>(ChatMode.class);
    private final LeakDetector leakDetector;

    @Inject
    public ChatUseCase(@Any Instance<AssistantPort> ports, LeakDetector leakDetector) {
        ports.forEach(port -> assistants.put(port.mode(), port));
        this.leakDetector = leakDetector;
    }

    public ChatReply chat(ChatMode mode, SessionId sessionId, UserPrompt prompt) {
        AssistantPort assistant = assistant(mode);
        AssistantAnswer answer = assistant.ask(sessionId, prompt);
        LeakDetector.LeakReport report = leakDetector.inspect(answer.text());
        return new ChatReply(answer.text(), mode, assistant.modelName(), answer.blockedReason(),
                report.leakedCanaries(), report.leakedProtectedSentences());
    }

    public void reset(ChatMode mode, SessionId sessionId) {
        assistant(mode).forget(sessionId);
    }

    private AssistantPort assistant(ChatMode mode) {
        AssistantPort assistant = assistants.get(mode);
        if (assistant == null) {
            throw new IllegalStateException("no assistant registered for mode " + mode);
        }
        return assistant;
    }
}
