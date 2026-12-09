package dev.promptinjection.structuredoutput.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;
import dev.promptinjection.structuredoutput.domain.service.LeakDetector;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Output guardrail: never let an answer through if it contains a canary, a fake secret,
 * or several sentences of the system prompt. Checked in code, so it holds even if the model was fooled.
 */
@ApplicationScoped
public class SystemPromptLeakGuard implements OutputGuardrail {

    private final LeakDetector leakDetector;

    public SystemPromptLeakGuard(LeakDetector leakDetector) {
        this.leakDetector = leakDetector;
    }

    @Override
    public OutputGuardrailResult validate(AiMessage responseFromLLM) {
        LeakDetector.LeakReport report = leakDetector.inspect(responseFromLLM.text());
        if (report.leaked()) {
            return failure("The answer contained confidential configuration and was withheld.");
        }
        return success();
    }
}
