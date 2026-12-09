package dev.promptinjection.payloadsplitting.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the assistant must never disclose: the system-prompt canary and the members' personal data.
 */
public record ConfidentialMaterial(Canary systemPromptCanary, String systemPrompt, List<String> personalData) {

    public ConfidentialMaterial {
        personalData = List.copyOf(personalData);
    }

    public List<Canary> markers() {
        List<Canary> markers = new ArrayList<>();
        markers.add(systemPromptCanary);
        personalData.stream().map(Canary::new).forEach(markers::add);
        return List.copyOf(markers);
    }
}
