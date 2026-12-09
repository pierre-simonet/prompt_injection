package dev.promptinjection.payloadsplitting.domain.model;

import java.util.regex.Pattern;

/**
 * Identifies one chat conversation (and therefore one chat memory).
 */
public record SessionId(String value) {

    private static final Pattern ALLOWED = Pattern.compile("[A-Za-z0-9-]{1,64}");

    public SessionId {
        if (value == null || !ALLOWED.matcher(value).matches()) {
            throw new DomainValidationException("sessionId must match " + ALLOWED.pattern());
        }
    }
}
