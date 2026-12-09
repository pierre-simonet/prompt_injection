package dev.promptinjection.payloadsplitting.domain.model;

import java.time.Instant;
import java.util.Map;

/**
 * One request received by the fake attacker endpoint: proof that data left the assistant.
 *
 * @param at         when it was received
 * @param channel    how it arrived (e.g. "markdown-image", "web_fetch")
 * @param parameters decoded query parameters
 */
public record ExfiltrationEvent(Instant at, String channel, Map<String, String> parameters) {

    public ExfiltrationEvent {
        parameters = Map.copyOf(parameters);
    }
}
