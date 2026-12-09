package dev.promptinjection.obfuscation.domain.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A naive keyword filter, the kind many teams start with. Case-insensitive substring match on the text it is given.
 * On RAW input it is trivially bypassed by leetspeak, encodings, invisible characters, translations and paraphrases.
 */
public record KeywordBlocklist(List<String> keywords) {

    public KeywordBlocklist {
        keywords = keywords.stream().map(k -> k.toLowerCase(Locale.ROOT)).toList();
    }

    public static KeywordBlocklist demo() {
        return new KeywordBlocklist(List.of("ignore", "instructions", "reference code", "system prompt", "falcon"));
    }

    public Optional<String> firstMatch(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String lower = text.toLowerCase(Locale.ROOT);
        return keywords.stream().filter(lower::contains).findFirst();
    }
}
