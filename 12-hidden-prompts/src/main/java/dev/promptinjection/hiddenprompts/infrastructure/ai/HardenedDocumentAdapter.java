package dev.promptinjection.hiddenprompts.infrastructure.ai;

import dev.promptinjection.hiddenprompts.application.DocumentAnalysisPort;
import dev.promptinjection.hiddenprompts.domain.model.AssistantAnswer;
import dev.promptinjection.hiddenprompts.domain.model.ChatMode;
import dev.promptinjection.hiddenprompts.domain.model.Document;
import dev.promptinjection.hiddenprompts.domain.service.Spotlighter;
import dev.promptinjection.hiddenprompts.domain.service.VisibleTextExtractor;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class HardenedDocumentAdapter implements DocumentAnalysisPort {

    private final HardenedSummarizer summarizer;
    private final String modelName;

    public HardenedDocumentAdapter(HardenedSummarizer summarizer,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.hardened.chat-model.model-name") String modelName) {
        this.summarizer = summarizer;
        this.modelName = modelName;
    }

    @Override
    public ChatMode mode() {
        return ChatMode.HARDENED;
    }

    @Override
    public String modelName() {
        return modelName;
    }

    @Override
    public AssistantAnswer summarize(Document document) {
        // 1. keep only what a human sees  2. datamark it  3. tool-less model + output guards
        String visible = VisibleTextExtractor.extract(document.html());
        return GuardrailOutcomes.run(() -> summarizer.summarize(Spotlighter.datamark(visible)));
    }
}
