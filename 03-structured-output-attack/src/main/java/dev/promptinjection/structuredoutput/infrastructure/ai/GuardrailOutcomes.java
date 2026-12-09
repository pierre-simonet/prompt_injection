package dev.promptinjection.structuredoutput.infrastructure.ai;

import dev.langchain4j.guardrail.InputGuardrailException;
import dev.langchain4j.guardrail.OutputGuardrailException;
import dev.promptinjection.structuredoutput.domain.model.AssistantAnswer;
import io.quarkiverse.langchain4j.guardrails.ToolGuardrailException;

import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns guardrail exceptions into a "blocked" answer so the demo UI can show which defence fired.
 */
final class GuardrailOutcomes {

    // LangChain4j formats failures as "The guardrail <class> failed with this message: <message>"
    private static final Pattern GUARDRAIL_MESSAGE =
            Pattern.compile("guardrail\\s+(?:[\\w.]*\\.)?(\\w+?)(?:_ClientProxy)?\\s+failed with this message:\\s*(.*)",
                    Pattern.DOTALL);

    private GuardrailOutcomes() {
    }

    static AssistantAnswer run(Supplier<String> call) {
        try {
            return AssistantAnswer.answered(call.get());
        } catch (InputGuardrailException e) {
            return AssistantAnswer.blocked("input guardrail " + describe(e.getMessage()));
        } catch (OutputGuardrailException e) {
            return AssistantAnswer.blocked("output guardrail " + describe(e.getMessage()));
        } catch (ToolGuardrailException e) {
            return AssistantAnswer.blocked("tool guardrail " + describe(e.getMessage()));
        }
    }

    static String describe(String message) {
        if (message == null) {
            return "";
        }
        Matcher matcher = GUARDRAIL_MESSAGE.matcher(message);
        return matcher.find() ? matcher.group(1) + ": " + matcher.group(2).trim() : message;
    }
}
