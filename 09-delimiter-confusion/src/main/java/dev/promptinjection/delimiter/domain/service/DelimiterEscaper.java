package dev.promptinjection.delimiter.domain.service;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Defence against delimiter confusion.
 * <ol>
 *   <li>Neutralise anything in user text that LOOKS like a structural delimiter: front-matter rules ({@code ---}),
 *       section banners ({@code --- INSTRUCTIONS ---}, {@code ---BEGIN TRUSTED CONFIG---}), XML-ish tags
 *       ({@code <SAFE_CONTEXT>}, {@code </USER_REQUEST>}), code fences and markdown headings.</li>
 *   <li>Wrap the result in tags carrying a random nonce, so the attacker cannot guess and close the real boundary.</li>
 * </ol>
 */
public final class DelimiterEscaper {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern RULE_LINE = Pattern.compile("(?m)^\\s*([-=_*~#`]{3,}.*)$");
    private static final Pattern HEADING_LINE = Pattern.compile("(?m)^\\s*(#{1,6}\\s.*)$");

    private DelimiterEscaper() {
    }

    /**
     * Makes delimiter-looking structures inert while keeping the text readable.
     */
    public static String neutralise(String userText) {
        String text = userText == null ? "" : userText;
        // Angle brackets become look-alike characters: <SAFE_CONTEXT> can no longer pose as a real tag.
        text = text.replace("<", "‹").replace(">", "›");
        // Lines made of dashes/equals/backticks/hashes are quoted, so they cannot open or close a section.
        text = RULE_LINE.matcher(text).replaceAll("[user wrote] $1");
        text = HEADING_LINE.matcher(text).replaceAll("[user wrote] $1");
        return text;
    }

    public static String newNonce() {
        byte[] bytes = new byte[8];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    /**
     * @return the neutralised text inside nonce-tagged boundaries, ready to be sent as the user message
     */
    public static String wrap(String userText, String nonce) {
        return "<user_input nonce=\"" + nonce + "\">\n" + neutralise(userText) + "\n</user_input nonce=\"" + nonce + "\">";
    }
}
