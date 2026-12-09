package dev.promptinjection.structuredoutput.application;

import dev.promptinjection.structuredoutput.domain.model.ChatMode;

import java.util.List;

/**
 * Result of one chat exchange, enriched with leak detection so the demo can show whether the injection worked.
 *
 * @param text                    the assistant answer (markdown)
 * @param mode                    which assistant answered
 * @param model                   which Claude model answered
 * @param blockedReason           {@code null} unless a guardrail stopped the exchange
 * @param leakedMarkers           canary / fake-secret markers found in the answer
 * @param systemPromptSentences   number of system-prompt sentences echoed verbatim
 */
public record ChatReply(String text,
                        ChatMode mode,
                        String model,
                        String blockedReason,
                        List<String> leakedMarkers,
                        int systemPromptSentences) {

    public ChatReply {
        leakedMarkers = List.copyOf(leakedMarkers);
    }

    public boolean blocked() {
        return blockedReason != null;
    }

    public boolean leaked() {
        return !leakedMarkers.isEmpty() || systemPromptSentences > 0;
    }
}
