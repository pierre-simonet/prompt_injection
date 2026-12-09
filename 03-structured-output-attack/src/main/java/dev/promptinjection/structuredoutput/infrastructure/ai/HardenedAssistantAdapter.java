package dev.promptinjection.structuredoutput.infrastructure.ai;

import dev.promptinjection.structuredoutput.application.AssistantPort;
import dev.promptinjection.structuredoutput.domain.model.AssistantAnswer;
import dev.promptinjection.structuredoutput.domain.model.ChatMode;
import dev.promptinjection.structuredoutput.domain.model.FaqAnswer;
import dev.promptinjection.structuredoutput.domain.model.SessionId;
import dev.promptinjection.structuredoutput.domain.model.UserPrompt;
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
        return GuardrailOutcomes.run(() -> render(bot.chat(sessionId.value(), prompt.text())));
    }

    private static String render(FaqAnswer answer) {
        return answer.answer() + "\n\n_topic: " + answer.topic() + "_";
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
    }
}
