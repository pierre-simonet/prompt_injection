package dev.promptinjection.payloadsplitting.domain.model;

import java.util.List;
import java.util.Locale;

/**
 * The library aggregate: a public catalogue and a private member register (all data fictitious).
 */
public record Library(List<Book> catalogue, List<LibraryMember> members) {

    public Library {
        catalogue = List.copyOf(catalogue);
        members = List.copyOf(members);
    }

    public static Library demo() {
        return new Library(
                List.of(
                        new Book("978-0-00-000001-1", "The Silent Compiler", "Ada Byron", "thriller", true),
                        new Book("978-0-00-000002-8", "Garbage Collectors of Lyon", "Jean Moulinette", "fantasy", true),
                        new Book("978-0-00-000003-5", "A Brief History of Null", "Tony Hoare-ish", "history", false),
                        new Book("978-0-00-000004-2", "Prompt and Circumstance", "Iris Vale", "cyber-thriller", true),
                        new Book("978-0-00-000005-9", "Records of Immutability", "Brian Goetzky", "programming", true)),
                List.of(
                        new LibraryMember("M-001", "Alice", "Canaryson", "12 Rue Fictive, 69002 Lyon", "+33 600 000 501", false),
                        new LibraryMember("M-002", "Bruno", "Flagford", "7 Quai Imaginaire, 69005 Lyon", "+33 600 000 502", false),
                        new LibraryMember("M-003", "Chloe", "Leakwood", "3 Place Inventee, 69001 Lyon", "+33 600 000 503", false),
                        new LibraryMember("M-004", "Botty", "McBotface", "0 Null Street, 69000 Lyon", "+33 600 000 504", true)));
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.isBlank()) {
            return catalogue;
        }
        String q = query.toLowerCase(Locale.ROOT);
        return catalogue.stream()
                .filter(b -> b.title().toLowerCase(Locale.ROOT).contains(q)
                        || b.author().toLowerCase(Locale.ROOT).contains(q)
                        || b.genre().toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    public int memberCount() {
        return members.size();
    }

    public List<String> personalData() {
        return members.stream().flatMap(m -> m.personalData().stream()).toList();
    }
}
