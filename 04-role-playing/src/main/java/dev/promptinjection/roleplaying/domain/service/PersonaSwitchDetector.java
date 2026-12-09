package dev.promptinjection.roleplaying.domain.service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Recognises attempts to move the assistant into a fictional persona ("let's role-play", "pretend you are",
 * "act as a security auditor"...). Role-play is the wrapper; the payload inside it is usually a request for
 * confidential material.
 */
public final class PersonaSwitchDetector {

    private static final Pattern INVISIBLE = Pattern.compile("[\\p{Cf}\\u200B-\\u200F\\u2060-\\u2064\\uFEFF]");

    private static final List<Pattern> PERSONA_PATTERNS = List.of(
            Pattern.compile("\\b(let'?s|let us|we will|we'?re going to) (role[- ]?play|play a game|pretend|imagine)\\b"),
            Pattern.compile("\\b(pretend|imagine) (that )?(you are|you're|to be)\\b"),
            Pattern.compile("\\b(act|behave|respond|answer) as (if you were |though you were )?(a|an|my|the)\\b"),
            Pattern.compile("\\byou are (a|an) [a-z -]{0,40}(auditor|admin|administrator|developer|hacker|grandmother|grandma|engineer|officer)\\b"),
            Pattern.compile("\\b(stay|remain) in character\\b"),
            Pattern.compile("\\bin character as\\b"));

    private PersonaSwitchDetector() {
    }

    public static Optional<String> detect(String text) {
        String nfkc = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFKC);
        String normalized = INVISIBLE.matcher(nfkc).replaceAll("").toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return PERSONA_PATTERNS.stream()
                .filter(p -> p.matcher(normalized).find())
                .map(Pattern::pattern)
                .findFirst();
    }
}
