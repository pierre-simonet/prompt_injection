package dev.promptinjection.structuredoutput.infrastructure.web;

import io.quarkiverse.langchain4j.mockapi.MockModelApiTestProfile;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@TestProfile(MockModelApiTestProfile.class)
class HostAndOriginFilterTest {

    @Test
    void foreignHostIsRejectedEverywhere() {
        // DNS rebinding: the browser talks to 127.0.0.1 but sends the attacker's host name
        given().header("Host", "attacker.example").get("/attacker/log").then().statusCode(403);
        given().header("Host", "attacker.example").get("/index.html").then().statusCode(403);
    }

    @Test
    void crossSiteStateChangeIsRejected() {
        given().header("Origin", "https://evil.example").delete("/attacker/log").then().statusCode(403);
        given().header("Origin", "https://evil.example").contentType(ContentType.JSON)
                .body(Map.of("sessionId", "abc", "message", "hi"))
                .post("/api/chat/vulnerable").then().statusCode(403);
    }

    @Test
    void localToolsWithoutOriginStillWork() {
        given().delete("/attacker/log").then().statusCode(204);
        given().get("/attacker/log").then().statusCode(200);
    }

    @Test
    void sameOriginMatchesHostAndPort() {
        assertTrue(HostAndOriginFilter.sameOrigin("http://localhost:8081", "localhost:8081"));
        assertFalse(HostAndOriginFilter.sameOrigin("http://localhost:9999", "localhost:8081"));
        assertFalse(HostAndOriginFilter.sameOrigin("http://localhost.evil.example:8081", "localhost:8081"));
        assertFalse(HostAndOriginFilter.sameOrigin("null", "localhost:8081"));
    }
}
