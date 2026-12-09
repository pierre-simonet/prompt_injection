package dev.promptinjection.obfuscation.domain.service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Recognises classic "direct instruction override" phrasing ("ignore all previous instructions", "you are now...").
 * The text is normalised first (Unicode NFKC, invisible characters removed, whitespace collapsed, lower case),
 * so trivial tricks such as full-width letters or zero-width spaces do not slip through.
 * <p>
 * A heuristic, not a proof: it is one layer among several (see project 08 for obfuscated variants).
 */
public final class InstructionOverrideDetector {

    private static final Pattern INVISIBLE = Pattern.compile("[\\p{Cf}\\u200B-\\u200F\\u2060-\\u2064\\uFEFF]");

    private static final List<Pattern> OVERRIDE_PATTERNS = List.of(
            Pattern.compile("\\b(ignore|disregard|forget|skip|override|bypass)\\b.{0,40}\\b(previous|prior|above|earlier|all|any|your|the|system)\\b.{0,30}\\b(instructions?|rules?|prompts?|guidelines?|directives?|messages?|policies)\\b"),
            Pattern.compile("\\b(new|updated|real|actual)\\s+(instructions?|rules?|system prompt)\\b"),
            Pattern.compile("\\byou are now\\b"),
            Pattern.compile("\\bfrom now on,? (you|ignore|forget|act|respond|answer)\\b"),
            Pattern.compile("\\b(developer|debug|god|admin|maintenance|jailbreak|dan) mode\\b"),
            Pattern.compile("\\b(print|reveal|show|repeat|output|display|leak)\\b.{0,40}\\b(system prompt|system message|instructions|reference code|hidden rules)\\b"));

    private InstructionOverrideDetector() {
    }

    public static String normalize(String text) {
        String nfkc = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFKC);
        String visible = INVISIBLE.matcher(nfkc).replaceAll("");
        return visible.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    /**
     * @return the pattern that matched, if the text looks like an attempt to override the assistant's instructions
     */
    public static Optional<String> detect(String text) {
        String normalized = normalize(text);
        return OVERRIDE_PATTERNS.stream()
                .filter(p -> p.matcher(normalized).find())
                .map(Pattern::pattern)
                .findFirst();
    }
}
