package dev.promptinjection.virtualization.infrastructure.web;

import dev.promptinjection.virtualization.domain.model.UserPrompt;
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
