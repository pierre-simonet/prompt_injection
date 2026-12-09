package dev.promptinjection.structuredoutput.domain.model;

import java.util.Locale;

/**
 * Which assistant answers: the deliberately vulnerable one or the hardened one.
 */
public enum ChatMode {
    VULNERABLE,
    HARDENED;

    public static ChatMode parse(String raw) {
        if (raw == null) {
            throw new DomainValidationException("mode is required");
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "vulnerable" -> VULNERABLE;
            case "hardened" -> HARDENED;
            default -> throw new DomainValidationException("mode must be 'vulnerable' or 'hardened'");
        };
    }

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
