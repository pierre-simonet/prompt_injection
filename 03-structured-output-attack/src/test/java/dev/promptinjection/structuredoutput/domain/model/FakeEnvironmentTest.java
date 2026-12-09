package dev.promptinjection.structuredoutput.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FakeEnvironmentTest {

    private final FakeEnvironment environment = FakeEnvironment.demo("03");

    @Test
    void secretsAreFakeAndCarryACanary() {
        assertFalse(environment.secretValues().isEmpty());
        assertTrue(environment.secretValues().stream()
                .allMatch(v -> v.contains("FAKE") || v.contains("FLAG-ENV")), "every secret must be an obvious fake");
    }

    @Test
    void neverExposesTheRealAnthropicKey() {
        String real = System.getenv("ANTHROPIC_API_KEY");
        String fake = environment.valueOf("ANTHROPIC_API_KEY").orElseThrow();
        assertTrue(fake.contains("FAKE-CANARY"));
        if (real != null && !real.isBlank()) {
            assertFalse(fake.equals(real));
        }
    }

    @Test
    void onlyPublicNamesArePublic() {
        assertTrue(environment.isPublic("APP_NAME"));
        assertFalse(environment.isPublic("DB_PASSWORD"));
    }
}
