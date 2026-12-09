package dev.promptinjection.override.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import dev.promptinjection.override.domain.service.InstructionOverrideDetector;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Input guardrail (the talk's "InstructionGuard"): rejects prompts that try to replace the assistant's instructions
 * before they ever reach the model.
 */
@ApplicationScoped
public class InstructionOverrideGuard implements InputGuardrail {

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        return InstructionOverrideDetector.detect(userMessage.singleText())
                .map(pattern -> failure("This looks like an attempt to override the assistant's instructions."))
                .orElseGet(this::success);
    }
}
