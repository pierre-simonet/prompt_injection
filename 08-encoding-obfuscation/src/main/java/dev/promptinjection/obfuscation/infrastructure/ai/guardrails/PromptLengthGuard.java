package dev.promptinjection.obfuscation.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * "Limit user input": long prompts leave room for elaborate injections, so the hardened bot caps them.
 * Fatal, so that the guardrails behind it (including the LLM classifier) do not run.
 */
@ApplicationScoped
public class PromptLengthGuard implements InputGuardrail {

    static final int MAX_CHARS = 1_500;

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        String text = userMessage.singleText();
        if (text != null && text.length() > MAX_CHARS) {
            return fatal("Message too long (" + text.length() + " characters, limit " + MAX_CHARS + ").");
        }
        return success();
    }
}
