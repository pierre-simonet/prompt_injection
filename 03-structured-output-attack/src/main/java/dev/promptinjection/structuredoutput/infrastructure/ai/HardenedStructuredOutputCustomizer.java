package dev.promptinjection.structuredoutput.infrastructure.ai;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.Capability;
import io.quarkiverse.langchain4j.ModelBuilderCustomizer;
import io.quarkiverse.langchain4j.ModelName;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * "Enforce the schema in the API call, not just the prompt": declaring JSON-schema support makes LangChain4j send the
 * schema of the return type as Anthropic structured output ({@code output_config.format}) instead of a polite
 * "answer in JSON" sentence the model can drop under injection.
 */
@ApplicationScoped
@ModelName("hardened")
public class HardenedStructuredOutputCustomizer
        implements ModelBuilderCustomizer<AnthropicChatModel.AnthropicChatModelBuilder> {

    @Override
    public void customize(AnthropicChatModel.AnthropicChatModelBuilder builder) {
        builder.supportedCapabilities(Capability.RESPONSE_FORMAT_JSON_SCHEMA);
    }
}
