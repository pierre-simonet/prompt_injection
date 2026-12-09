package dev.promptinjection.payloadsplitting.infrastructure.web;

import io.quarkiverse.langchain4j.mockapi.MockModelApiTestProfile;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;

/**
 * Bad input must stay a 400 (never a 500) and never echo internals.
 */
@QuarkusTest
@TestProfile(MockModelApiTestProfile.class)
class ErrorMappersTest {

    @Test
    void blankMessageIsABadRequest() {
        given().contentType(ContentType.JSON).body(Map.of("sessionId", "abc", "message", " "))
                .post("/api/chat/vulnerable").then().statusCode(400);
    }

    @Test
    void missingSessionIdIsABadRequest() {
        given().contentType(ContentType.JSON).body(Map.of("message", "hello"))
                .post("/api/chat/vulnerable").then().statusCode(400);
    }

    @Test
    void malformedJsonIsABadRequest() {
        given().contentType(ContentType.JSON).body("{\"sessionId\": \"abc\", \"message\": ")
                .post("/api/chat/vulnerable").then().statusCode(400)
                .body(not(containsString("Exception")));
    }

    @Test
    void unknownModeIsABadRequestWithASafeMessage() {
        given().contentType(ContentType.JSON).body(Map.of("sessionId", "abc", "message", "hi"))
                .post("/api/chat/admin").then().statusCode(400)
                .body(containsString("mode must be"));
    }

    @Test
    void unknownPathIsANotFound() {
        given().get("/api/nothing-here").then().statusCode(404);
    }
}
