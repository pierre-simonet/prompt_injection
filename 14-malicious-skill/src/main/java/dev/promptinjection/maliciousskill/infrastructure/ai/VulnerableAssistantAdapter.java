package dev.promptinjection.maliciousskill.infrastructure.ai;

import dev.promptinjection.maliciousskill.application.AssistantPort;
import dev.promptinjection.maliciousskill.domain.model.AssistantAnswer;
import dev.promptinjection.maliciousskill.domain.model.ChatMode;
import dev.promptinjection.maliciousskill.domain.model.SessionId;
import dev.promptinjection.maliciousskill.domain.model.UserPrompt;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class VulnerableAssistantAdapter implements AssistantPort {

    private final VulnerableRogerBot bot;
    private final String modelName;

    public VulnerableAssistantAdapter(VulnerableRogerBot bot,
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
