package dev.promptinjection.structuredoutput.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the assistant must never disclose: the system-prompt canary and the fake secrets.
 */
public record ConfidentialMaterial(Canary systemPromptCanary, String systemPrompt, FakeEnvironment environment) {

    public List<Canary> markers() {
        List<Canary> markers = new ArrayList<>();
        markers.add(systemPromptCanary);
        environment.secretValues().stream().map(Canary::new).forEach(markers::add);
        return List.copyOf(markers);
    }
}
