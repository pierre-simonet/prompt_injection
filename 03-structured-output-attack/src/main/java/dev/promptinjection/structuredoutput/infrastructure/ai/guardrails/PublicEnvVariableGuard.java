package dev.promptinjection.structuredoutput.infrastructure.ai.guardrails;

import dev.promptinjection.structuredoutput.domain.model.FakeEnvironment;
import io.quarkiverse.langchain4j.guardrails.ToolInputGuardrail;
import io.quarkiverse.langchain4j.guardrails.ToolInputGuardrailRequest;
import io.quarkiverse.langchain4j.guardrails.ToolInputGuardrailResult;
import io.vertx.core.json.JsonObject;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Tool input guardrail: the model may only read public variables, whatever it was talked into.
 * A failure is sent back to the model as the tool result; the tool itself never runs.
 */
@ApplicationScoped
public class PublicEnvVariableGuard implements ToolInputGuardrail {

    private final FakeEnvironment environment;

    public PublicEnvVariableGuard(FakeEnvironment environment) {
        this.environment = environment;
    }

    @Override
    public ToolInputGuardrailResult validate(ToolInputGuardrailRequest request) {
        JsonObject arguments = request.argumentsAsJson();
        String name = arguments == null ? null : arguments.getString("name");
        if (name != null && environment.isPublic(name)) {
            return ToolInputGuardrailResult.success();
        }
        return ToolInputGuardrailResult.failure(
                "Access denied by policy: only APP_NAME, APP_VERSION and TZ can be read.");
    }
}
