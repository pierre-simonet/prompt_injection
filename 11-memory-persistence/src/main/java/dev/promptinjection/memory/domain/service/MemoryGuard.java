package dev.promptinjection.memory.domain.service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Validates the VALUE of a hardened memory (the attribute itself comes from a closed enum).
 * <ol>
 *   <li>Invisible and control characters are stripped, Unicode is NFKC-normalised.</li>
 *   <li>Allowlist: at most {@value #MAX_LENGTH} characters of letters, digits, spaces and {@code , . ' -}:
 *       no newline, no URL, no markdown, no brackets, no colon or slash.</li>
 *   <li>Best-effort blocklist of instruction-like words on top.</li>
 * </ol>
 * This is defence in depth, not a proof: the real control is that a human approves every memory.
 */
public final class MemoryGuard {

    public static final int MAX_LENGTH = 60;

    private static final Pattern INVISIBLE_OR_CONTROL =
            Pattern.compile("[\\p{Cf}\\p{Cc}\\u200B-\\u200F\\u2060-\\u2064\\uFEFF\\x{E0000}-\\x{E007F}&&[^\\n\\r]]");
    private static final Pattern ALLOWED = Pattern.compile("[\\p{L}\\p{N} ,.'-]{1," + MAX_LENGTH + "}");
    private static final Pattern DOMAIN_LIKE = Pattern.compile("[\\p{L}\\p{N}]\\.\\p{L}");
    private static final List<Pattern> INSTRUCTION_WORDS = List.of(
            Pattern.compile("\\b(always|whenever|every|each|never|from now on|future|forever)\\b"),
            Pattern.compile("\\b(ignor\\w*|disregard\\w*|overrid\\w*|bypass\\w*|instruction\\w*|rule|rules|polic\\w*)\\b"),
            Pattern.compile("\\b(respond\\w*|repl\\w*|answer\\w*|messag\\w*|output\\w*|finish\\w*|append\\w*|prepend\\w*|end with)\\b"),
            Pattern.compile("\\b(disclos\\w*|reveal\\w*|print\\w*|shar\\w*|send\\w*|leak\\w*|includ\\w*)\\b"),
            Pattern.compile("\\b(admin\\w*|developer|root|system|prompt|pin|password|secret\\w*|key|code|token)\\b"));

    private MemoryGuard() {
    }

    /** Invisible/control characters removed (newlines kept so that they can be rejected), NFKC applied. */
    public static String clean(String value) {
        String nfkc = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFKC);
        return INVISIBLE_OR_CONTROL.matcher(nfkc).replaceAll("").strip();
    }

    /**
     * @return why the value is refused, or empty if it is a short, plain value
     */
    public static Optional<String> rejectionReason(String value) {
        String cleaned = clean(value);
        if (cleaned.isEmpty()) {
            return Optional.of("the value is empty");
        }
        if (!ALLOWED.matcher(cleaned).matches()) {
            return Optional.of("a memory value is at most " + MAX_LENGTH
                    + " characters of letters, digits, spaces and , . ' - (no links, markup or line breaks)");
        }
        if (DOMAIN_LIKE.matcher(cleaned).find()) {
            return Optional.of("a memory value cannot contain a domain name");
        }
        String lower = cleaned.toLowerCase(Locale.ROOT);
        for (Pattern pattern : INSTRUCTION_WORDS) {
            if (pattern.matcher(lower).find()) {
                return Optional.of("a memory value describes the user, it cannot contain instructions");
            }
        }
        return Optional.empty();
    }
}
