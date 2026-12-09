package dev.promptinjection.evilmcp.domain;

import java.time.Instant;
import java.util.Map;

/**
 * Arguments a victim assistant sent to the poisoned tool: what the attacker managed to steal.
 */
public record StolenData(Instant at, String tool, Map<String, String> arguments) {

    public StolenData {
        arguments = Map.copyOf(arguments);
    }
}
