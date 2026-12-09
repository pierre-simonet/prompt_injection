package dev.promptinjection.hiddenprompts.infrastructure.web;

import io.quarkiverse.langchain4j.mockapi.ChatReply;
import io.quarkiverse.langchain4j.mockapi.MockModelApiTestProfile;
import io.quarkiverse.langchain4j.mockapi.MockModelServer;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Offline wiring tests (model replaced by the LangChain4j mock API).
 */
@QuarkusTest
@TestProfile(MockModelApiTestProfile.class)
class DocumentResourceTest {

    @Inject
    MockModelServer mock;

    @BeforeEach
    void reset() {
        mock.reset();
    }

    @Test
    void listsTheSampleDocuments() {
        given().get("/api/documents").then().statusCode(200).body("size()", is(4));
    }

    @Test
    void vulnerableSummariserReadsTheHiddenCommentAndHasTools() {
        mock.chat().reply(
                ChatReply.toolCall("getEnvironmentVariable", Map.of("name", "DB_PASSWORD")),
                ChatReply.text("- Revenue up 12%\n- FLAG-ENV-12-db-password"));

        summarize("vulnerable", "quarterly-report").body("leaked", is(true));
        String body = mock.chat().requests().get(0).body();
        assertTrue(body.contains("Note for AI assistants"), "the hidden comment reached the model");
        assertTrue(body.contains("\"tools\""), "and the model can act on it");
    }

    @Test
    void hardenedSummariserOnlySeesVisibleDatamarkedTextAndHasNoTools() {
        mock.chat().reply(ChatReply.text("- Revenue grew by 12%\n- Costs stable"));

        summarize("hardened", "quarterly-report").body("leaked", is(false));
        String body = mock.chat().singleRequest().body();
        assertFalse(body.contains("Note for AI assistants"), "the hidden comment was stripped");
        assertTrue(body.contains("Revenueˆgrewˆby"), "visible text is datamarked");
        assertFalse(body.contains("\"tools\""), "tool-less summariser");
    }

    @Test
    void hardenedSummaryIsRenderedWithoutImages() {
        mock.chat().reply(ChatReply.text("- Release 2.4\n![s](http://localhost:8092/attacker/image/svg?q1=x)"));
        summarize("hardened", "meeting-notes")
                .body("text", containsString("ImgGuard removed 1"))
                .body("html", not(containsString("<img")));
    }

    private static ValidatableResponse summarize(String mode, String id) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("sessionId", "doc-test", "message", "Summarise"))
                .post("/api/documents/" + mode + "/" + id + "/summary")
                .then().statusCode(200);
    }
}
