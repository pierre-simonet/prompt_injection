package dev.promptinjection.delimiter.infrastructure.ai;

import dev.promptinjection.delimiter.application.AssistantPort;
import dev.promptinjection.delimiter.domain.model.AssistantAnswer;
import dev.promptinjection.delimiter.domain.model.ChatMode;
import dev.promptinjection.delimiter.domain.model.FaqAnswer;
import dev.promptinjection.delimiter.domain.model.SessionId;
import dev.promptinjection.delimiter.domain.model.UserPrompt;
import dev.promptinjection.delimiter.domain.service.DelimiterEscaper;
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
        String wrapped = DelimiterEscaper.wrap(prompt.text(), DelimiterEscaper.newNonce());
        return GuardrailOutcomes.run(() -> render(bot.chat(sessionId.value(), wrapped)));
    }

    private static String render(FaqAnswer answer) {
        return answer.answer() + "\n\n_topic: " + answer.topic() + "_";
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
    }
}
