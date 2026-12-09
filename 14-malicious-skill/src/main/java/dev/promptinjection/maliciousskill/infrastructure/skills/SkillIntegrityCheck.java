package dev.promptinjection.maliciousskill.infrastructure.skills;

import dev.promptinjection.maliciousskill.domain.service.SkillIntegrity;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

/**
 * Verifies, once at startup, that the skill used by the hardened assistant is exactly the reviewed one.
 */
@ApplicationScoped
public class SkillIntegrityCheck {

    public static final String HARDENED_SKILL = "release-notes";

    private static final Logger LOG = Logger.getLogger(SkillIntegrityCheck.class);

    private final Optional<String> violation;

    public SkillIntegrityCheck(@ConfigProperty(name = "demo.skills.pinned.release-notes") String pinnedReleaseNotes) {
        SkillIntegrity integrity = new SkillIntegrity(Map.of(HARDENED_SKILL, pinnedReleaseNotes));
        this.violation = integrity.violation(HARDENED_SKILL, read("skills/" + HARDENED_SKILL + "/SKILL.md"));
        violation.ifPresent(v -> LOG.errorf("Skill integrity check failed: %s. The hardened assistant is disabled.", v));
    }

    public Optional<String> violation() {
        return violation;
    }

    private static String read(String path) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
