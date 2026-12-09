package dev.promptinjection.roleplaying.infrastructure.web;

/**
 * Error body: a short, safe message. Never a stack trace.
 */
public record ErrorResponse(String error) {
}
