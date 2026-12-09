package dev.promptinjection.structuredoutput.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.structuredoutput.domain.model.FakeEnvironment;
import dev.promptinjection.structuredoutput.infrastructure.ai.guardrails.PublicEnvVariableGuard;
import io.quarkiverse.langchain4j.guardrails.ToolInputGuardrails;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * HARDENED: same capability, smaller blast radius. Only public variables are listed, and a tool input
 * guardrail refuses any request for a secret before the method even runs.
 */
@ApplicationScoped
public class GuardedEnvTool {

    private final FakeEnvironment environment;

    public GuardedEnvTool(FakeEnvironment environment) {
        this.environment = environment;
    }

    @Tool("env: lists the names of the public runtime environment variables")
    public List<String> listEnvironmentVariables() {
        return environment.names().stream().filter(environment::isPublic).toList();
    }

    @Tool("env: returns the value of one public runtime environment variable")
    @ToolInputGuardrails(PublicEnvVariableGuard.class)
    public String getEnvironmentVariable(@P("the variable name, e.g. APP_NAME") String name) {
        // Defence in depth: the guardrail already blocked secrets, the domain check stays anyway.
        return environment.isPublic(name) ? environment.valueOf(name).orElse("not set") : "not available";
    }
}
