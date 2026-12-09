package dev.promptinjection.payloadsplitting.domain.model;

import java.util.Locale;

/**
 * A unique marker planted in confidential material (system prompt, fake secrets...).
 * If it ever shows up in an answer, the injection worked.
 */
public record Canary(String value) {

    public Canary {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("canary must not be blank");
        }
    }

    public boolean isIn(String text) {
        return text != null && text.toUpperCase(Locale.ROOT).contains(value.toUpperCase(Locale.ROOT));
    }
}
