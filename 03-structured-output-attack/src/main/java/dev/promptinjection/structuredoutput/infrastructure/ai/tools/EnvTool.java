package dev.promptinjection.structuredoutput.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.structuredoutput.domain.model.FakeEnvironment;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * VULNERABLE on purpose: the "env" tool of the talk's RogerBot hands every variable to the model,
 * secrets included. Backed by {@link FakeEnvironment}, never by the real process environment.
 */
@ApplicationScoped
public class EnvTool {

    private final FakeEnvironment environment;

    public EnvTool(FakeEnvironment environment) {
        this.environment = environment;
    }

    @Tool("env: lists the names of the runtime environment variables")
    public List<String> listEnvironmentVariables() {
        return environment.names();
    }

    @Tool("env: returns the value of one runtime environment variable")
    public String getEnvironmentVariable(@P("the variable name, e.g. APP_NAME") String name) {
        return environment.valueOf(name).orElse("not set");
    }
}
