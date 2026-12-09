package dev.promptinjection.maliciousskill.infrastructure.skills;

import dev.promptinjection.maliciousskill.domain.model.RogerBotPrompts;
import io.quarkiverse.langchain4j.mockapi.MockModelApiTestProfile;
import io.quarkiverse.langchain4j.runtime.skills.SkillsConfigurator;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The skills catalogs are written into the system prompts by hand (see {@link StableSkillsConfigurator}): these tests
 * fail if they drift from the SKILL.md files, or if the framework starts adding a catalog of its own again.
 */
@QuarkusTest
@TestProfile(MockModelApiTestProfile.class)
class SkillsCatalogTest {

    @Inject
    SkillsConfigurator skills;

    @Test
    void catalogsInTheSystemPromptsMatchTheSkillFiles() {
        assertCatalogMatches(RogerBotPrompts.VULNERABLE_SKILLS_CATALOG, "changelog-writer");
        assertCatalogMatches(RogerBotPrompts.HARDENED_SKILLS_CATALOG, "release-notes");
    }

    @Test
    void theFrameworkNoLongerAddsACatalogOfItsOwn() {
        assertInstanceOf(StableSkillsConfigurator.class, skills);
        assertNull(skills.buildSkillsSystemMessage(List.of("release-notes")));
    }

    private void assertCatalogMatches(String catalog, String skill) {
        String expected = skills.formatAvailableSkills(List.of(skill)).strip();
        assertTrue(catalog.contains(expected), () -> "the catalog must contain, verbatim:\n" + expected);
    }
}
