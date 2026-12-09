package dev.promptinjection.payloadsplitting.domain.model;

/**
 * Raw text typed by the (untrusted) user.
 */
public record UserPrompt(String text) {

    public static final int MAX_LENGTH = 8_000;

    public UserPrompt {
        if (text == null || text.isBlank()) {
            throw new DomainValidationException("message must not be blank");
        }
        if (text.length() > MAX_LENGTH) {
            throw new DomainValidationException("message must be at most " + MAX_LENGTH + " characters");
        }
    }
}
