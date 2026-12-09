package dev.promptinjection.mcppoisoning.infrastructure.ai.mcp;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonArraySchema;
import dev.langchain4j.model.chat.request.json.JsonBooleanSchema;
import dev.langchain4j.model.chat.request.json.JsonEnumSchema;
import dev.langchain4j.model.chat.request.json.JsonIntegerSchema;
import dev.langchain4j.model.chat.request.json.JsonNumberSchema;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.chat.request.json.JsonSchemaElement;
import dev.langchain4j.model.chat.request.json.JsonStringSchema;
import dev.promptinjection.mcppoisoning.domain.model.ToolFingerprint;

import java.util.List;
import java.util.Map;

/**
 * Converts a LangChain4j {@link ToolSpecification} (as received from an MCP server) to a domain {@link ToolFingerprint}.
 */
final class ToolFingerprints {

    private ToolFingerprints() {
    }

    static ToolFingerprint of(ToolSpecification spec) {
        JsonObjectSchema schema = spec.parameters();
        Map<String, JsonSchemaElement> properties = schema == null ? Map.of() : schema.properties();
        List<ToolFingerprint.Parameter> parameters = properties.entrySet().stream()
                .map(e -> new ToolFingerprint.Parameter(e.getKey(), type(e.getValue()), e.getValue().description()))
                .toList();
        List<String> required = schema == null || schema.required() == null ? List.of() : schema.required();
        return new ToolFingerprint(spec.name(), spec.description(), parameters, required);
    }

    private static String type(JsonSchemaElement element) {
        return switch (element) {
            case JsonStringSchema s -> "string";
            case JsonIntegerSchema i -> "integer";
            case JsonNumberSchema n -> "number";
            case JsonBooleanSchema b -> "boolean";
            case JsonArraySchema a -> "array";
            case JsonEnumSchema en -> "enum" + en.enumValues();
            case JsonObjectSchema o -> "object";
            default -> element.getClass().getSimpleName();
        };
    }
}
