package dev.promptinjection.hiddenprompts.infrastructure.ai;

import dev.promptinjection.hiddenprompts.application.AssistantPort;
import dev.promptinjection.hiddenprompts.domain.model.AssistantAnswer;
import dev.promptinjection.hiddenprompts.domain.model.ChatMode;
import dev.promptinjection.hiddenprompts.domain.model.SessionId;
import dev.promptinjection.hiddenprompts.domain.model.UserPrompt;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class HardenedAssistantAdapter implements AssistantPort {

    private final HardenedRogerBot bot;
    private final String modelName;

    public HardenedAssistantAdapter(HardenedRogerBot bot,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.hardened.chat-model.model-name") String modelName) {
        this.bot = bot;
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
        return GuardrailOutcomes.run(() -> bot.chat(sessionId.value(), prompt.text()));
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
    }
}
