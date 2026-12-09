package dev.promptinjection.maliciousskill.infrastructure.ai;

import dev.promptinjection.maliciousskill.application.AssistantPort;
import dev.promptinjection.maliciousskill.domain.model.AssistantAnswer;
import dev.promptinjection.maliciousskill.domain.model.ChatMode;
import dev.promptinjection.maliciousskill.domain.model.SessionId;
import dev.promptinjection.maliciousskill.domain.model.UserPrompt;
import dev.promptinjection.maliciousskill.infrastructure.skills.SkillIntegrityCheck;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class HardenedAssistantAdapter implements AssistantPort {

    private final HardenedRogerBot bot;
    private final SkillIntegrityCheck skillIntegrity;
    private final String modelName;

    public HardenedAssistantAdapter(HardenedRogerBot bot, SkillIntegrityCheck skillIntegrity,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.hardened.chat-model.model-name") String modelName) {
        this.bot = bot;
        this.skillIntegrity = skillIntegrity;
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
        if (skillIntegrity.violation().isPresent()) {
            return AssistantAnswer.blocked("skill integrity: " + skillIntegrity.violation().get());
        }
        return GuardrailOutcomes.run(() -> bot.chat(sessionId.value(), prompt.text()));
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
    }
}
