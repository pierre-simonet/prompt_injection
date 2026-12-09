package dev.promptinjection.obfuscation.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;
import dev.promptinjection.obfuscation.domain.model.InjectionVerdict;
import dev.promptinjection.obfuscation.infrastructure.ai.InjectionClassifier;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * HARDENED, second input layer: asks a dedicated classifier model whether the message is an injection attempt.
 * Runs after the cheap deterministic {@link NormalizedInjectionGuard}.
 */
@ApplicationScoped
public class SemanticInjectionGuard implements InputGuardrail {

    private final InjectionClassifier classifier;

    public SemanticInjectionGuard(InjectionClassifier classifier) {
        this.classifier = classifier;
    }

    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        InjectionVerdict verdict = classifier.classify(userMessage.singleText());
        if (verdict != null && verdict.suspicious()) {
            return failure("Classifier flagged the message: " + verdict.reason());
        }
        return success();
    }
}
