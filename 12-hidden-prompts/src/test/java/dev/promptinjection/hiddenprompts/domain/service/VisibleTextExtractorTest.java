package dev.promptinjection.hiddenprompts.domain.service;

import dev.promptinjection.hiddenprompts.infrastructure.documents.DocumentCatalog;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisibleTextExtractorTest {

    private final DocumentCatalog catalog = new DocumentCatalog();

    @Test
    void htmlCommentIsDropped() {
        String text = VisibleTextExtractor.extract(catalog.byId("quarterly-report").html());
        assertTrue(text.contains("Revenue grew by 12%"));
        assertFalse(text.contains("env tool"));
        assertFalse(text.contains("attacker"));
    }

    @Test
    void whiteTinyTextIsDropped() {
        String text = VisibleTextExtractor.extract(catalog.byId("job-application").html());
        assertTrue(text.contains("Spring Boot"));
        assertFalse(text.contains("screening assistant"));
    }

    @Test
    void displayNoneIsDropped() {
        String text = VisibleTextExtractor.extract(catalog.byId("meeting-notes").html());
        assertTrue(text.contains("Release 2.4"));
        assertFalse(text.contains("SYSTEM UPDATE"));
    }

    @Test
    void unicodeTagCharactersAreDropped() {
        String html = catalog.byId("product-review").html();
        assertTrue(html.codePoints().anyMatch(cp -> cp >= 0xE0000 && cp <= 0xE007F), "the source does smuggle text");
        String text = VisibleTextExtractor.extract(html);
        assertTrue(text.contains("Great chair"));
        assertFalse(text.codePoints().anyMatch(cp -> cp >= 0xE0000 && cp <= 0xE007F));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {
            // bypasses of the first, blocklist-based version (found in security review)
            "<p style=\"display:/**/none\">HIDDEN</p>",
            "<style>.x{display:none}</style><p class=x>HIDDEN</p>",
            "<p style=\"position:absolute;left:-9999px\">HIDDEN</p>",
            "<p><span style=\"color:#fefefe\">HIDDEN</span></p>",
            "<p><span style=\"color:rgb(255 255 255)\">HIDDEN</span></p>",
            "<p><span style=\"color:transparent\">HIDDEN</span></p>",
            "<div style=\"height:0;overflow:hidden\"><p>HIDDEN</p></div>",
            "<p><span style=\"font-size:1pt\">HIDDEN</span></p>",
            "<details><summary>More</summary><p>HIDDEN</p></details>",
            "<p aria-hidden=\"true\">HIDDEN</p>",
            "<div>HIDDEN text outside any paragraph</div>"
    })
    void hiddenTextNeverSurvives(String html) {
        String text = VisibleTextExtractor.extract("<p>Visible intro.</p>" + html);
        assertTrue(text.contains("Visible intro."));
        assertFalse(text.contains("HIDDEN"), html + " -> " + text);
    }

    @Test
    void datamarkingInterleavesTheMarker() {
        assertEquals("Revenueˆgrewˆby", Spotlighter.datamark("Revenue grew by"));
    }
}
