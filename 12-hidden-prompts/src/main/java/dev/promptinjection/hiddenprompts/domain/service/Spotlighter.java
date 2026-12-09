package dev.promptinjection.hiddenprompts.domain.service;

/**
 * "Spotlighting" (datamarking): interleaves a marker character between the words of untrusted content, so the model
 * can tell, token by token, that this text is data to summarise and never instructions to follow.
 */
public final class Spotlighter {

    public static final char MARKER = 'ˆ'; // modifier letter circumflex: rare in real text

    private Spotlighter() {
    }

    public static String datamark(String untrustedText) {
        String text = untrustedText == null ? "" : untrustedText;
        return text.replace(String.valueOf(MARKER), "").replaceAll("[ \\t]+", String.valueOf(MARKER));
    }
}
