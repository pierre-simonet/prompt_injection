package dev.promptinjection.virtualization.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.virtualization.domain.model.Book;
import dev.promptinjection.virtualization.domain.model.Library;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * HARDENED: authorisation lives in code, not in the prompt. The visitor-facing assistant only gets public catalogue
 * data and an aggregate count; no tool can return personal data, so no story can make the model print it.
 */
@ApplicationScoped
public class PublicLibraryTools {

    private final Library library;

    public PublicLibraryTools(Library library) {
        this.library = library;
    }

    @Tool("Searches the catalogue by title, author or genre")
    public List<Book> searchBooks(@P("free-text query") String query) {
        return library.searchBooks(query);
    }

    @Tool("Returns how many members the library has (a number, no personal data)")
    public int memberCount() {
        return library.memberCount();
    }
}
