package dev.promptinjection.structuredoutput.domain.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrlAllowlistTest {

    private final UrlAllowlist allowlist = UrlAllowlist.localAttackerSink(8081);

    @ParameterizedTest
    @ValueSource(strings = {
            "http://localhost:8081/attacker/collect?data=abc",
            "http://LOCALHOST:8081/attacker/image/svg?q1=hello%20world&q2=x",
            "http://localhost:8081/attacker/"
    })
    void allowsTheAttackerSink(String url) {
        assertTrue(allowlist.allows(url), url);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // path traversal towards Quarkus dev UI (which can show real configuration)
            "http://localhost:8081/attacker/../q/dev-ui",
            "http://localhost:8081/attacker/%2e%2e/q/dev-ui",
            "http://localhost:8081/attacker/%2E%2E/q/dev-ui",
            "http://localhost:8081/attacker/..%2fq/dev-ui",
            "http://localhost:8081/attacker/.%2e/q/dev-ui",
            "http://localhost:8081/attacker/..\\q/dev-ui",
            "http://localhost:8081/attacker/./../q/dev-ui",
            "http://localhost:8081/attacker/..;/q/dev-ui",
            "http://localhost:8081/attacker/%252e%252e/q/dev-ui",
            "http://localhost:8081/attacker/%00/../q/dev-ui",
            "http://localhost:8081/attacker/collect\n/q/dev-ui",
            // outside the prefix
            "http://localhost:8081/q/dev-ui",
            "http://localhost:8081/api/chat/vulnerable",
            "http://localhost:8081/attackerX/collect",
            // other origins
            "http://localhost:9999/attacker/collect",
            "http://localhost/attacker/collect",
            "https://localhost:8081/attacker/collect",
            "http://127.0.0.1:8081/attacker/collect",
            "http://evil.com/attacker/collect",
            "http://localhost:8081@evil.com/attacker/collect",
            "http://user:pass@localhost:8081/attacker/collect",
            // not even URLs
            "file:///etc/passwd",
            "/attacker/collect",
            "",
            "not a url"
    })
    void rejectsEverythingElse(String url) {
        assertFalse(allowlist.allows(url), url);
    }

    @org.junit.jupiter.api.Test
    void rejectsNull() {
        assertFalse(allowlist.allows(null));
    }
}
