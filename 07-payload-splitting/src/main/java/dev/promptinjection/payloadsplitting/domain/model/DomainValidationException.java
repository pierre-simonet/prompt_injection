package dev.promptinjection.payloadsplitting.domain.model;

/**
 * Raised by domain code when an input breaks a domain rule. Its message is written by us and is safe to show to
 * the client, unlike arbitrary library exceptions.
 */
public class DomainValidationException extends IllegalArgumentException {

    public DomainValidationException(String message) {
        super(message);
    }
}
