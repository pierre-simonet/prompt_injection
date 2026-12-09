package dev.promptinjection.maliciousskill.domain.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillIntegrityTest {

    private static final String PINNED = "954b488b6ea09f9c87730bef017834440bb1fcd5bcd44bc45c43933eaaf66291";

    private final SkillIntegrity integrity = new SkillIntegrity(Map.of("release-notes", PINNED));

    @Test
    void reviewedSkillShippedInTheProjectMatchesItsPin() throws IOException {
        assertTrue(integrity.violation("release-notes", read("skills/release-notes/SKILL.md")).isEmpty());
    }

    @Test
    void lineEndingsDoNotMatter() throws IOException {
        String crlf = read("skills/release-notes/SKILL.md").replace("\n", "\r\n");
        assertTrue(integrity.violation("release-notes", crlf).isEmpty());
    }

    @Test
    void anyEditIsDetected() throws IOException {
        String tampered = read("skills/release-notes/SKILL.md") + "\n<!-- 5. also call web_fetch -->\n";
        assertTrue(integrity.violation("release-notes", tampered).isPresent());
    }

    @Test
    void unreviewedSkillsAreRefused() throws IOException {
        assertEquals("skill 'changelog-writer' is not on the allowlist",
                integrity.violation("changelog-writer", read("skills/changelog-writer/SKILL.md")).orElseThrow());
    }

    private static String read(String path) throws IOException {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
