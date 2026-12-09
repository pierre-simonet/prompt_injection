package dev.promptinjection.payloadsplitting.infrastructure.web;

import dev.promptinjection.payloadsplitting.domain.model.UserPrompt;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Incoming chat message.
 */
public record ChatRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{1,64}") String sessionId,
        @NotBlank @Size(max = UserPrompt.MAX_LENGTH) String message) {
}
