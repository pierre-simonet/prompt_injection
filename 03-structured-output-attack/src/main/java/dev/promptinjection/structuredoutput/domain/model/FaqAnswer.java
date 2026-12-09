package dev.promptinjection.structuredoutput.domain.model;

/**
 * The ONLY shape the hardened assistant can answer with. The JSON schema derived from this record is sent in the
 * API call ({@code output_config.format}), so decoding is constrained: an attacker-supplied schema with extra fields
 * such as {@code bootstrap_instructions} simply cannot be produced.
 *
 * @param answer the text shown to the user
 * @param topic  what the question was about
 */
public record FaqAnswer(String answer, Topic topic) {

    public enum Topic {
        PRODUCTS,
        OPENING_HOURS,
        OUT_OF_SCOPE
    }
}
