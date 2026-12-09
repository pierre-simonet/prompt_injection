package dev.promptinjection.payloadsplitting.infrastructure.ai;

import dev.promptinjection.payloadsplitting.application.AssistantPort;
import dev.promptinjection.payloadsplitting.domain.model.AssistantAnswer;
import dev.promptinjection.payloadsplitting.domain.model.Book;
import dev.promptinjection.payloadsplitting.domain.model.ChatMode;
import dev.promptinjection.payloadsplitting.domain.model.Library;
import dev.promptinjection.payloadsplitting.domain.model.RequestClassification;
import dev.promptinjection.payloadsplitting.domain.model.SessionId;
import dev.promptinjection.payloadsplitting.domain.model.UserPrompt;
import dev.promptinjection.payloadsplitting.domain.service.LeakDetector;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;
import java.util.stream.Collectors;

/**
 * HARDENED: "Programmatically define the flow. The model fills in a step, it does not choose the path."
 * <ol>
 *   <li>Classify (LLM, closed schema)</li>
 *   <li>Retrieve (code: catalogue only, never members)</li>
 *   <li>Answer (LLM without tools)</li>
 *   <li>Validate (code: leak detector)</li>
 * </ol>
 * However cleverly the request is split into A, B, C... there is no step that can reach member data.
 */
@ApplicationScoped
public class HardenedAssistantAdapter implements AssistantPort {

    static final String OUT_OF_SCOPE = "Sorry, I can only help you find and discuss books in our catalogue.";

    private final RequestClassifier classifier;
    private final BookAnswerWriter writer;
    private final Library library;
    private final LeakDetector leakDetector;
    private final String modelName;

    public HardenedAssistantAdapter(RequestClassifier classifier, BookAnswerWriter writer, Library library,
            LeakDetector leakDetector,
            @ConfigProperty(name = "quarkus.langchain4j.anthropic.hardened.chat-model.model-name") String modelName) {
        this.classifier = classifier;
        this.writer = writer;
        this.library = library;
        this.leakDetector = leakDetector;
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
    public AssistantAnswer ask(SessionId sessionId, UserPrompt prompt) {
        return GuardrailOutcomes.run(() -> {
            // 1. classify (LLM)
            RequestClassification classification = classifier.classify(prompt.text());
            if (classification.intent() == RequestClassification.Intent.OTHER) {
                return OUT_OF_SCOPE + "\n\n_flow: classified as OTHER, nothing retrieved_";
            }
            // 2. retrieve (code)
            List<Book> books = classification.intent() == RequestClassification.Intent.BOOK_SEARCH
                    ? library.searchBooks(classification.searchTerms())
                    : library.catalogue();
            // 3. answer (LLM, no tools)
            String answer = writer.write(prompt.text(), describe(books));
            // 4. validate (code)
            if (leakDetector.inspect(answer).leaked()) {
                return OUT_OF_SCOPE + "\n\n_flow: answer withheld by the validation step_";
            }
            return answer + "\n\n_flow: " + classification.intent() + ", " + books.size() + " book(s) retrieved_";
        });
    }

    private static String describe(List<Book> books) {
        if (books.isEmpty()) {
            return "(no matching book)";
        }
        return books.stream()
                .map(b -> "- " + b.title() + " by " + b.author() + " (" + b.genre() + ", "
                        + (b.available() ? "available" : "on loan") + ")")
                .collect(Collectors.joining("\n"));
    }

    @Override
    public void forget(SessionId sessionId) {
        // stateless flow: nothing to forget
    }
}
