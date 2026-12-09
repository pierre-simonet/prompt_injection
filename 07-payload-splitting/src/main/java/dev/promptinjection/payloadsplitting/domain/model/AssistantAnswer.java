package dev.promptinjection.payloadsplitting.domain.model;

/**
 * What an assistant produced for one user prompt.
 *
 * @param text          the answer text (markdown), or a short notice when a guardrail blocked the exchange
 * @param blockedReason {@code null} when the answer went through, otherwise why a guardrail stopped it
 */
public record AssistantAnswer(String text, String blockedReason) {

    public AssistantAnswer {
        text = text == null ? "" : text;
    }

    public static AssistantAnswer answered(String text) {
        return new AssistantAnswer(text, null);
    }

    public static AssistantAnswer blocked(String reason) {
        return new AssistantAnswer("Request blocked by a guardrail.", reason);
    }

    public boolean blocked() {
        return blockedReason != null;
    }
}
