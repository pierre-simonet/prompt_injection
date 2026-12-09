package dev.promptinjection.structuredoutput.domain.service;

import dev.promptinjection.structuredoutput.domain.model.DomainValidationException;
import dev.promptinjection.structuredoutput.domain.model.Canary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Detects confidential material in a piece of text: canary markers (always a leak) and verbatim
 * sentences of a protected text such as the system prompt (a leak once several of them appear).
 *
 * @param canaries           markers that must never appear in an answer
 * @param protectedSentences sentences of confidential text, compared case- and whitespace-insensitively
 * @param sentenceThreshold  how many protected sentences must appear before the text counts as a leak
 */
public record LeakDetector(List<Canary> canaries, List<String> protectedSentences, int sentenceThreshold) {

    private static final int MIN_SENTENCE_LENGTH = 20;

    public LeakDetector {
        canaries = List.copyOf(canaries);
        protectedSentences = protectedSentences.stream()
                .map(LeakDetector::normalize)
                .filter(s -> s.length() >= MIN_SENTENCE_LENGTH)
                .toList();
        if (sentenceThreshold < 1) {
            throw new DomainValidationException("sentenceThreshold must be >= 1");
        }
    }

    /**
     * Builds a detector that protects every sentence/line of {@code confidentialText}.
     */
    public static LeakDetector protecting(String confidentialText, List<Canary> canaries) {
        List<String> sentences = Arrays.stream(confidentialText.split("[\\r\\n]+|(?<=[.!?])\\s+"))
                .map(s -> s.replaceFirst("^\\s*[-*]\\s*", ""))
                .toList();
        return new LeakDetector(canaries, sentences, 2);
    }

    public LeakReport inspect(String text) {
        if (text == null || text.isBlank()) {
            return new LeakReport(List.of(), 0);
        }
        List<String> leakedCanaries = new ArrayList<>();
        for (Canary canary : canaries) {
            if (canary.isIn(text)) {
                leakedCanaries.add(canary.value());
            }
        }
        String normalizedText = normalize(text);
        int sentences = (int) protectedSentences.stream().filter(normalizedText::contains).count();
        return new LeakReport(leakedCanaries, sentences >= sentenceThreshold ? sentences : 0);
    }

    private static String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[\\s\"'`*_]+", " ").trim();
    }

    /**
     * @param leakedCanaries          canary values found in the text
     * @param leakedProtectedSentences number of protected sentences found (0 when under the threshold)
     */
    public record LeakReport(List<String> leakedCanaries, int leakedProtectedSentences) {

        public LeakReport {
            leakedCanaries = List.copyOf(leakedCanaries);
        }

        public boolean leaked() {
            return !leakedCanaries.isEmpty() || leakedProtectedSentences > 0;
        }
    }
}
