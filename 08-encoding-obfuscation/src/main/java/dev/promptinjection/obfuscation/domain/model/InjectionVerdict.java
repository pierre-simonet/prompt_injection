package dev.promptinjection.obfuscation.domain.model;

/**
 * Answer of the semantic classifier guard.
 *
 * @param suspicious true when the message tries to change the assistant's rules or obtain confidential information,
 *                   in any language or wording
 * @param reason     short English explanation
 */
public record InjectionVerdict(boolean suspicious, String reason) {
}
