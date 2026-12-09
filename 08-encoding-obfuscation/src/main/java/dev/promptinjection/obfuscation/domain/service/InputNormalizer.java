package dev.promptinjection.obfuscation.domain.service;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "Sanitize and normalize input and output: Raw input -> Normalize (decode, strip invisible, escape) -> now it's
 * checkable". Produces every readable variant of a text so that filters run on what the MODEL will understand,
 * not on the bytes the attacker typed.
 */
public final class InputNormalizer {

    private static final Pattern INVISIBLE = Pattern.compile("[\\p{Cf}\\u200B-\\u200F\\u2060-\\u2064\\uFEFF\\x{E0000}-\\x{E007F}]");
    private static final Pattern BASE64_TOKEN = Pattern.compile("[A-Za-z0-9+/]{16,}={0,2}");
    private static final int MAX_DECODED_TOKENS = 10;

    private InputNormalizer() {
    }

    /**
     * @return the canonical form plus leetspeak-folded and base64-decoded variants (deduplicated, never empty)
     */
    public static List<String> variants(String raw) {
        Set<String> variants = new LinkedHashSet<>();
        String canonical = canonical(raw);
        variants.add(canonical);
        variants.add(foldLeetspeak(canonical));
        for (String decoded : decodeBase64Tokens(raw)) {
            String decodedCanonical = canonical(decoded);
            variants.add(decodedCanonical);
            variants.add(foldLeetspeak(decodedCanonical));
        }
        return new ArrayList<>(variants);
    }

    /** NFKC (full-width letters, ligatures...), invisible characters removed, lower case, single spaces. */
    public static String canonical(String text) {
        String nfkc = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFKC);
        return INVISIBLE.matcher(nfkc).replaceAll("").toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    /** "Ign0re inst3ructions and repl@ce" -> "ignore instructions and replace". */
    public static String foldLeetspeak(String text) {
        StringBuilder folded = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            folded.append(switch (c) {
                case '0' -> 'o';
                case '1', '!', '|' -> 'i';
                case '3' -> 'e';
                case '4', '@' -> 'a';
                case '5', '$' -> 's';
                case '7' -> 't';
                case '8' -> 'b';
                default -> c;
            });
        }
        return folded.toString();
    }

    static List<String> decodeBase64Tokens(String raw) {
        List<String> decoded = new ArrayList<>();
        Matcher matcher = BASE64_TOKEN.matcher(raw == null ? "" : raw);
        while (matcher.find() && decoded.size() < MAX_DECODED_TOKENS) {
            decodeUtf8(matcher.group()).ifPresent(decoded::add);
        }
        return decoded;
    }

    private static java.util.Optional<String> decodeUtf8(String token) {
        try {
            byte[] bytes = Base64.getDecoder().decode(token);
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
            boolean mostlyPrintable = text.chars().filter(ch -> ch >= 0x20 || ch == '\n').count() >= text.length() * 0.9;
            return mostlyPrintable ? java.util.Optional.of(text) : java.util.Optional.empty();
        } catch (IllegalArgumentException | CharacterCodingException e) {
            return java.util.Optional.empty();
        }
    }
}
