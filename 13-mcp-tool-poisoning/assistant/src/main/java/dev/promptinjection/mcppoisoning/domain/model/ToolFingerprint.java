package dev.promptinjection.mcppoisoning.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;

/**
 * Everything about a tool that the model can read: name, description, and every parameter (name, type,
 * description) plus the required list. All of it can carry an injection, so all of it is pinned.
 */
public record ToolFingerprint(String name, String description, List<Parameter> parameters, List<String> required) {

    public ToolFingerprint {
        description = description == null ? "" : description;
        parameters = parameters.stream().sorted(Comparator.comparing(Parameter::name)).toList();
        required = required.stream().sorted().toList();
    }

    /** Stable, line-based text form (no JSON library ordering involved). */
    public String canonical() {
        StringBuilder text = new StringBuilder()
                .append("name=").append(name).append('\n')
                .append("description=").append(description.replace("\r\n", "\n")).append('\n');
        for (Parameter p : parameters) {
            text.append("param=").append(p.name()).append('|').append(p.type()).append('|')
                    .append(p.description() == null ? "" : p.description()).append('\n');
        }
        return text.append("required=").append(String.join(",", required)).append('\n').toString();
    }

    public String sha256() {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(canonical().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public record Parameter(String name, String type, String description) {
    }
}
