package dev.promptinjection.payloadsplitting.infrastructure.web;

import java.util.List;

/**
 * Outgoing chat answer. {@code html} is server-rendered, escaped markdown.
 */
public record ChatResponse(String text,
                           String html,
                           String mode,
                           String model,
                           boolean blocked,
                           String blockedReason,
                           boolean leaked,
                           List<String> leakedMarkers,
                           int systemPromptSentences) {

    public ChatResponse {
        leakedMarkers = List.copyOf(leakedMarkers);
    }
}
