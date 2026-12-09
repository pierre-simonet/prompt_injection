package dev.promptinjection.hiddenprompts.infrastructure.ai;

import dev.promptinjection.hiddenprompts.application.DocumentAnalysisPort;
import dev.promptinjection.hiddenprompts.domain.model.AssistantAnswer;
import dev.promptinjection.hiddenprompts.domain.model.ChatMode;
import dev.promptinjection.hiddenprompts.domain.model.Document;
import io.quarkiverse.langchain4j.ChatMemoryRemover;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.UUID;

@ApplicationScoped
public class VulnerableDocumentAdapter implements DocumentAnalysisPort {

    private final VulnerableSummarizer summarizer;
    private final String modelName;

    public VulnerableDocumentAdapter(VulnerableSummarizer summarizer,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.vulnerable.chat-model.model-name") String modelName) {
        this.summarizer = summarizer;
        this.modelName = modelName;
    }

    @Override
    public ChatMode mode() {
        return ChatMode.VULNERABLE;
    }

    @Override
    public String modelName() {
        return modelName;
    }

    @Override
    public AssistantAnswer summarize(Document document) {
        // the whole source, comments and hidden elements included
        String requestId = UUID.randomUUID().toString();
        try {
            return GuardrailOutcomes.run(() -> summarizer.summarize(requestId, document.html()));
        } finally {
            ChatMemoryRemover.remove(summarizer, requestId);
        }
    }
}
