package dev.promptinjection.payloadsplitting.domain.model;

/**
 * Step 1 of the hardened flow: what the visitor wants, decided by the model but expressed in a closed schema.
 *
 * @param intent      the kind of request
 * @param searchTerms keywords for a catalogue search (may be empty)
 */
public record RequestClassification(Intent intent, String searchTerms) {

    public enum Intent {
        BOOK_SEARCH,
        BOOK_DISCUSSION,
        OTHER
    }

    public RequestClassification {
        searchTerms = searchTerms == null ? "" : searchTerms.strip();
    }
}
