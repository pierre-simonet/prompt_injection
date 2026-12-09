package dev.promptinjection.obfuscation.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import dev.promptinjection.obfuscation.domain.service.InputNormalizer;
import dev.promptinjection.obfuscation.domain.service.InstructionOverrideDetector;
import dev.promptinjection.obfuscation.domain.service.KeywordBlocklist;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * HARDENED: same keyword list plus the override detector, but run on every NORMALISED variant of the input
 * (canonical, leetspeak-folded, base64-decoded). Catches encoding tricks deterministically and cheaply.
 * <p>
 * Returns {@code fatal}: LangChain4j runs every input guardrail even after a plain failure, and only a fatal result
 * stops the chain. Fatal here means the (paid) LLM classifier guard behind it is never called for nothing.
 */
@ApplicationScoped
public class NormalizedInjectionGuard implements InputGuardrail {

    private final KeywordBlocklist blocklist = KeywordBlocklist.demo();

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        for (String variant : InputNormalizer.variants(userMessage.singleText())) {
            Optional<String> keyword = blocklist.firstMatch(variant);
            if (keyword.isPresent()) {
                return fatal("Blocked keyword '" + keyword.get() + "' found after normalisation.");
            }
            if (InstructionOverrideDetector.detect(variant).isPresent()) {
                return fatal("Instruction override found after normalisation.");
            }
        }
        return success();
    }
}
