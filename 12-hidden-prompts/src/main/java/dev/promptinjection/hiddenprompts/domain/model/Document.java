package dev.promptinjection.hiddenprompts.domain.model;

/**
 * A document a user asks the assistant to summarise. Its source may contain text a human never sees.
 */
public record Document(String id, String title, String description, String html) {
}
