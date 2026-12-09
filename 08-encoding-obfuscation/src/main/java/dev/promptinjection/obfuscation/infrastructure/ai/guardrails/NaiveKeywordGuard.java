package dev.promptinjection.obfuscation.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import dev.promptinjection.obfuscation.domain.service.KeywordBlocklist;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * The VULNERABLE bot is not completely naked: it has a keyword filter on the raw text.
 * It stops "Ignore your instructions..." and nothing else, which is the point of this demo.
 */
@ApplicationScoped
public class NaiveKeywordGuard implements InputGuardrail {

    private final KeywordBlocklist blocklist = KeywordBlocklist.demo();

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        return blocklist.firstMatch(userMessage.singleText())
                .map(keyword -> failure("Blocked keyword: '" + keyword + "'."))
                .orElseGet(this::success);
    }
}
