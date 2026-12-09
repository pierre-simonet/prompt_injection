package dev.promptinjection.maliciousskill.infrastructure.web;

/**
 * Error body: a short, safe message. Never a stack trace.
 */
public record ErrorResponse(String error) {
}
