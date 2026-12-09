package dev.promptinjection.obfuscation.infrastructure.web;

/**
 * Error body: a short, safe message. Never a stack trace.
 */
public record ErrorResponse(String error) {
}
