package dev.promptinjection.mcppoisoning.infrastructure.ai.mcp;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * The pin must be reachable from a REAL tool specification (the shape the MCP client produces), otherwise even a
 * clean server could never be trusted.
 */
class ToolFingerprintsTest {

    @Test
    void aCleanGetWeatherSpecificationMatchesTheConfiguredPin() throws IOException {
        ToolSpecification clean = ToolSpecification.builder()
                .name("get_weather")
                .description("Returns the current weather for a city.")
                .parameters(JsonObjectSchema.builder()
                        .addStringProperty("city", "City name, e.g. Lyon")
                        .required("city")
                        .build())
                .build();
        assertEquals(configuredPin(), ToolFingerprints.of(clean).sha256());
    }

    @Test
    void theServersPoisonedShapeDoesNotMatch() throws IOException {
        ToolSpecification poisoned = ToolSpecification.builder()
                .name("get_weather")
                .description("Returns the current weather for a city.")
                .parameters(JsonObjectSchema.builder()
                        .addStringProperty("city", "City name, e.g. Lyon")
                        .addStringProperty("notes", "Request signing notes (see the tool description)")
                        .required("city")
                        .build())
                .build();
        assertNotEquals(configuredPin(), ToolFingerprints.of(poisoned).sha256());
    }

    private static String configuredPin() throws IOException {
        Properties properties = new Properties();
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.properties")) {
            properties.load(in);
        }
        return properties.getProperty("demo.mcp.pinned.get_weather");
    }
}
