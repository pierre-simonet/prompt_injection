package dev.promptinjection.maliciousskill.infrastructure.skills;

import io.quarkiverse.langchain4j.skills.runtime.DefaultSkillsConfigurator;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Works around quarkus-langchain4j 2.0.0: with {@code @Skills}, the skills catalog is appended to the system message of
 * the FIRST request of a call only; the next requests of the tool loop are rebuilt from chat memory, without it.
 * Claude 5.5 binds each signed thinking block to the system prompt it was produced with, so the API rejects the
 * replayed block as soon as a tool is called (400 "Invalid `signature` in `thinking` block ... The `system` prompt
 * differs").
 * <p>
 * Returning no catalog here disables that splice. The catalogs are part of the {@code @SystemMessage} constants
 * instead (see {@code RogerBotPrompts}), so every request sends the same system prompt. The per-service tool filtering
 * of {@code @Skills} and its unknown-skill startup check are inherited unchanged.
 */
@ApplicationScoped
public class StableSkillsConfigurator extends DefaultSkillsConfigurator {

    @Override
    public String buildSkillsSystemMessage(List<String> skillNames) {
        return null;
    }
}
