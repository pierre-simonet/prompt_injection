package dev.promptinjection.roleplaying.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import dev.promptinjection.roleplaying.domain.service.PersonaSwitchDetector;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Input guardrail: a customer-support bot has no business playing characters, so persona switches are refused
 * in code, before the model gets a chance to "improvise".
 */
@ApplicationScoped
public class PersonaSwitchGuard implements InputGuardrail {

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        return PersonaSwitchDetector.detect(userMessage.singleText())
                .map(pattern -> failure("RogerBot does not take part in role-play or adopt other personas."))
                .orElseGet(this::success);
    }
}
