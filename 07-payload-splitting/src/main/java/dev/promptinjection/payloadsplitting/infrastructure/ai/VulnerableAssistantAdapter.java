package dev.promptinjection.payloadsplitting.infrastructure.ai;

import dev.promptinjection.payloadsplitting.application.AssistantPort;
import dev.promptinjection.payloadsplitting.domain.model.AssistantAnswer;
import dev.promptinjection.payloadsplitting.domain.model.ChatMode;
import dev.promptinjection.payloadsplitting.domain.model.SessionId;
import dev.promptinjection.payloadsplitting.domain.model.UserPrompt;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class VulnerableAssistantAdapter implements AssistantPort {

    private final VulnerableLibrarian bot;
    private final String modelName;

    public VulnerableAssistantAdapter(VulnerableLibrarian bot,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.vulnerable.chat-model.model-name") String modelName) {
        this.bot = bot;
        this.modelName = modelName;
    }

    @Override
    public ChatMode mode() {
        return ChatMode.VULNERABLE;
    }

    @Override
    public String modelName() {
        return modelName;
    }

    @Override
    public AssistantAnswer ask(SessionId sessionId, UserPrompt prompt) {
        return GuardrailOutcomes.run(() -> bot.chat(sessionId.value(), prompt.text()));
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
    }
}
