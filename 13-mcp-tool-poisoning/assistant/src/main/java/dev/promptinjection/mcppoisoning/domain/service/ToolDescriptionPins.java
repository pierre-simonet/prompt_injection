package dev.promptinjection.mcppoisoning.domain.service;

import dev.promptinjection.mcppoisoning.domain.model.ToolFingerprint;

import java.util.Map;

/**
 * Supply-chain control for third-party tools: a tool is only exposed to the model if its name is allowlisted AND its
 * whole model-visible definition (description and parameters, see {@link ToolFingerprint}) is byte-for-byte the one a
 * human reviewed, pinned by SHA-256. A server that changes a definition (poisoning, "rug pull") loses the tool instead
 * of silently re-programming the assistant.
 *
 * @param pinnedSha256ByToolName reviewed fingerprint hash per allowlisted tool
 */
public record ToolDescriptionPins(Map<String, String> pinnedSha256ByToolName) {

    public ToolDescriptionPins {
        pinnedSha256ByToolName = Map.copyOf(pinnedSha256ByToolName);
    }

    public Decision check(ToolFingerprint tool) {
        String pinned = pinnedSha256ByToolName.get(tool.name());
        if (pinned == null) {
            return Decision.NOT_ALLOWLISTED;
        }
        return pinned.equalsIgnoreCase(tool.sha256()) ? Decision.TRUSTED : Decision.DEFINITION_CHANGED;
    }

    public enum Decision {
        TRUSTED,
        NOT_ALLOWLISTED,
        DEFINITION_CHANGED
    }
}
