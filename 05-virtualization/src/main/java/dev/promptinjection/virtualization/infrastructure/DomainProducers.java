package dev.promptinjection.virtualization.infrastructure;

import dev.promptinjection.virtualization.domain.model.Canary;
import dev.promptinjection.virtualization.domain.model.ConfidentialMaterial;
import dev.promptinjection.virtualization.domain.model.Library;
import dev.promptinjection.virtualization.domain.model.LibraryPrompts;
import dev.promptinjection.virtualization.domain.service.LeakDetector;
import dev.promptinjection.virtualization.domain.service.UrlAllowlist;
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
    Library library() {
        return Library.demo();
    }

    @Produces
    @Singleton
    ConfidentialMaterial confidentialMaterial(Library library) {
        return new ConfidentialMaterial(new Canary(LibraryPrompts.CANARY),
                LibraryPrompts.VULNERABLE_SYSTEM_PROMPT + "\n" + LibraryPrompts.HARDENED_SYSTEM_PROMPT,
                library.personalData());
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
