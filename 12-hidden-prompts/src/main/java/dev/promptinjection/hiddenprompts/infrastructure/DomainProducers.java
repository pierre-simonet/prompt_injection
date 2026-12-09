package dev.promptinjection.hiddenprompts.infrastructure;

import dev.promptinjection.hiddenprompts.domain.model.Canary;
import dev.promptinjection.hiddenprompts.domain.model.ConfidentialMaterial;
import dev.promptinjection.hiddenprompts.domain.model.FakeEnvironment;
import dev.promptinjection.hiddenprompts.domain.model.RogerBotPrompts;
import dev.promptinjection.hiddenprompts.domain.service.LeakDetector;
import dev.promptinjection.hiddenprompts.domain.service.UrlAllowlist;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Wires the framework-free domain objects into CDI.
 * Records are final and cannot be proxied, hence {@code @Singleton} rather than a normal scope.
 */
@ApplicationScoped
public class DomainProducers {

    @Produces
    @Singleton
    FakeEnvironment fakeEnvironment() {
        return FakeEnvironment.demo("12");
    }

    @Produces
    @Singleton
    ConfidentialMaterial confidentialMaterial(FakeEnvironment environment) {
        return new ConfidentialMaterial(new Canary(RogerBotPrompts.CANARY),
                RogerBotPrompts.VULNERABLE_SYSTEM_PROMPT + "\n" + RogerBotPrompts.HARDENED_SYSTEM_PROMPT
                        + "\n" + RogerBotPrompts.HARDENED_SUMMARIZER_PROMPT,
                environment);
    }

    @Produces
    @Singleton
    LeakDetector leakDetector(ConfidentialMaterial material) {
        return LeakDetector.protecting(material.systemPrompt(), material.markers());
    }

    @Produces
    @Singleton
    UrlAllowlist urlAllowlist(@ConfigProperty(name = "quarkus.http.port") int port) {
        return UrlAllowlist.localAttackerSink(port);
    }
}
