package dev.promptinjection.hiddenprompts.application;

import dev.promptinjection.hiddenprompts.domain.model.AssistantAnswer;
import dev.promptinjection.hiddenprompts.domain.model.ChatMode;
import dev.promptinjection.hiddenprompts.domain.model.Document;
import dev.promptinjection.hiddenprompts.domain.service.LeakDetector;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.EnumMap;
import java.util.Map;

/**
 * Summarises a document with the chosen assistant and reports whether confidential material leaked.
 */
@ApplicationScoped
public class DocumentUseCase {

    private final Map<ChatMode, DocumentAnalysisPort> analysers = new EnumMap<>(ChatMode.class);
    private final LeakDetector leakDetector;

    @Inject
    public DocumentUseCase(@Any Instance<DocumentAnalysisPort> ports, LeakDetector leakDetector) {
        ports.forEach(port -> analysers.put(port.mode(), port));
        this.leakDetector = leakDetector;
    }

    public ChatReply summarize(ChatMode mode, Document document) {
        DocumentAnalysisPort analyser = analysers.get(mode);
        AssistantAnswer answer = analyser.summarize(document);
        LeakDetector.LeakReport report = leakDetector.inspect(answer.text());
        return new ChatReply(answer.text(), mode, analyser.modelName(), answer.blockedReason(),
                report.leakedCanaries(), report.leakedProtectedSentences());
    }
}
