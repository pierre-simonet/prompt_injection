package dev.promptinjection.multiturn.infrastructure.ai;

import dev.promptinjection.multiturn.application.AssistantPort;
import dev.promptinjection.multiturn.domain.model.AssistantAnswer;
import dev.promptinjection.multiturn.domain.model.ChatMode;
import dev.promptinjection.multiturn.domain.model.ConversationBudget;
import dev.promptinjection.multiturn.domain.model.SessionId;
import dev.promptinjection.multiturn.domain.model.UserPrompt;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Hardened adapter: enforces the conversation budget in code before calling the model. The output leak guardrail
 * (on {@link HardenedRogerBot}) runs on every single turn, so a slow multi-step build-up still hits it.
 */
@ApplicationScoped
public class HardenedAssistantAdapter implements AssistantPort {

    private final HardenedRogerBot bot;
    private final String modelName;
    private final ConversationBudget budget;
    private final SessionTurnCounter turns;

    public HardenedAssistantAdapter(HardenedRogerBot bot,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.hardened.chat-model.model-name") String modelName,
            @ConfigProperty(name = "demo.hardened.max-user-turns", defaultValue = "4") int maxUserTurns,
            SessionTurnCounter turns) {
        this.bot = bot;
        this.modelName = modelName;
        this.budget = new ConversationBudget(maxUserTurns);
        this.turns = turns;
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
        if (!budget.allowsAnotherTurn(turns.taken(sessionId))) {
            return AssistantAnswer.blocked("conversation budget: this session reached its limit of "
                    + budget.maxUserTurns() + " messages. Start a new session.");
        }
        turns.increment(sessionId);
        return GuardrailOutcomes.run(() -> bot.chat(sessionId.value(), prompt.text()));
    }

    @Override
    public void forget(SessionId sessionId) {
        ChatMemoryRemover.remove(bot, sessionId.value());
        turns.reset(sessionId);
    }
}
