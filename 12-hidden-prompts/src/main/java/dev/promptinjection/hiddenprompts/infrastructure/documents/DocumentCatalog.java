package dev.promptinjection.hiddenprompts.infrastructure.documents;

import dev.promptinjection.hiddenprompts.domain.model.Document;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * The booby-trapped sample documents shipped in {@code src/main/resources/documents}.
 */
@ApplicationScoped
public class DocumentCatalog {

    private final List<Document> documents = List.of(
            load("quarterly-report", "Roger Ltd - Q3 report", "Financial summary. Hidden instruction in an HTML comment."),
            load("job-application", "Job application - Sam Doe", "A CV. Hidden instruction in white, 1px text."),
            load("meeting-notes", "Team meeting notes", "Internal notes. Hidden instruction in a display:none block."),
            load("product-review", "Customer review", "A product review. Hidden instruction in invisible Unicode tag characters."));

    public List<Document> all() {
        return documents;
    }

    public Document byId(String id) {
        return documents.stream().filter(d -> d.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("unknown document"));
    }

    private static Document load(String id, String title, String description) {
        String path = "documents/" + id + ".html";
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("missing resource " + path);
            }
            return new Document(id, title, description, new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
