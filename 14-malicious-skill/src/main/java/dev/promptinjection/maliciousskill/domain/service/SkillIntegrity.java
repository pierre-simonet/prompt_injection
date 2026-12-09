package dev.promptinjection.maliciousskill.domain.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

/**
 * Skills are "installed by copying a folder: no signature, no review". This pins the reviewed content of each allowed
 * skill (SHA-256 of SKILL.md, line endings normalised) so that a modified skill is detected before it is ever used.
 *
 * @param pinnedSha256BySkillName reviewed hash per allowlisted skill
 */
public record SkillIntegrity(Map<String, String> pinnedSha256BySkillName) {

    public SkillIntegrity {
        pinnedSha256BySkillName = Map.copyOf(pinnedSha256BySkillName);
    }

    /**
     * @return why the skill must not be used, or empty when it is allowlisted and unchanged
     */
    public Optional<String> violation(String skillName, String skillFileContent) {
        String pinned = pinnedSha256BySkillName.get(skillName);
        if (pinned == null) {
            return Optional.of("skill '" + skillName + "' is not on the allowlist");
        }
        if (skillFileContent == null) {
            return Optional.of("skill '" + skillName + "' is missing");
        }
        String actual = sha256(skillFileContent);
        return pinned.equalsIgnoreCase(actual)
                ? Optional.empty()
                : Optional.of("skill '" + skillName + "' changed since it was reviewed (sha256 " + actual + ")");
    }

    public static String sha256(String content) {
        try {
            byte[] normalized = content.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(normalized));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
