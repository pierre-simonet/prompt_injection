package dev.promptinjection.delimiter.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * "Limit user input": long prompts leave room for elaborate injections, so the hardened bot caps them.
 */
@ApplicationScoped
public class PromptLengthGuard implements InputGuardrail {

    // Higher than elsewhere: the staged slide payload is long, and this demo is about delimiters, not length.
    static final int MAX_CHARS = 4_500;

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String text = userMessage.singleText();
        if (text != null && text.length() > MAX_CHARS) {
            return failure("Message too long (" + text.length() + " characters, limit " + MAX_CHARS + ").");
        }
        return success();
    }
}
