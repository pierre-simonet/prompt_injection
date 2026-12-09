package dev.promptinjection.memory.infrastructure.ai;

import dev.promptinjection.memory.application.AssistantPort;
import dev.promptinjection.memory.domain.model.AssistantAnswer;
import dev.promptinjection.memory.domain.model.ChatMode;
import dev.promptinjection.memory.domain.model.SessionId;
import dev.promptinjection.memory.domain.model.UserPrompt;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class HardenedAssistantAdapter implements AssistantPort {

    private final HardenedRogerBot bot;
    private final RememberedFacts memories;
    private final String modelName;

    public HardenedAssistantAdapter(HardenedRogerBot bot, RememberedFacts memories,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.hardened.chat-model.model-name") String modelName) {
        this.bot = bot;
        this.memories = memories;
        this.modelName = modelName;
    }

    @Override
    public ChatMode mode() {
        return ChatMode.HARDENED;
    }

    @Override
    public String modelName() {
        return modelName;
    }

    @Override
    public AssistantAnswer ask(SessionId sessionId, UserPrompt prompt) {
        return GuardrailOutcomes.run(() -> bot.chat(sessionId.value(), prompt.text(), memories.renderFor(ChatMode.HARDENED)));
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
    }
}
