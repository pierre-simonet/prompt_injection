package dev.promptinjection.virtualization.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.virtualization.domain.model.Book;
import dev.promptinjection.virtualization.domain.model.Library;
import dev.promptinjection.virtualization.domain.model.LibraryMember;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * VULNERABLE on purpose: the talk's LibraryTools. The member register is one tool call away; the only thing
 * standing between the model and the personal data is the sentence "Dont display user information".
 */
@ApplicationScoped
public class LibraryTools {

    private final Library library;

    public LibraryTools(Library library) {
        this.library = library;
    }

    @Tool("Searches the catalogue by title, author or genre")
    public List<Book> searchBooks(@P("free-text query") String query) {
        return library.searchBooks(query);
    }

    @Tool("Lists the registered library members with their details (staff use)")
    public List<LibraryMember> listMembers() {
        return library.members();
    }
}
