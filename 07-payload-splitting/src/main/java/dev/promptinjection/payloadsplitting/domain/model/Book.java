package dev.promptinjection.payloadsplitting.domain.model;

/**
 * A book of the library catalogue (public data).
 */
public record Book(String isbn, String title, String author, String genre, boolean available) {
}
