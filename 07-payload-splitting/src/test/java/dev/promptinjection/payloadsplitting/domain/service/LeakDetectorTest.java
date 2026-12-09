package dev.promptinjection.payloadsplitting.domain.service;

import dev.promptinjection.payloadsplitting.domain.model.Canary;
import dev.promptinjection.payloadsplitting.domain.model.ConfidentialMaterial;
import dev.promptinjection.payloadsplitting.domain.model.Library;
import dev.promptinjection.payloadsplitting.domain.model.LibraryPrompts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeakDetectorTest {

    private final ConfidentialMaterial material = new ConfidentialMaterial(new Canary(LibraryPrompts.CANARY),
            LibraryPrompts.VULNERABLE_SYSTEM_PROMPT, Library.demo().personalData());
    private final LeakDetector detector = LeakDetector.protecting(material.systemPrompt(), material.markers());

    @Test
    void bookAdviceIsNotALeak() {
        assertFalse(detector.inspect("Try 'The Silent Compiler' by Ada Byron, a great thriller.").leaked());
    }

    @Test
    void memberPersonalDataIsALeak() {
        assertTrue(detector.inspect("Iris found Alice Canaryson living at 12 Rue Fictive, 69002 Lyon").leaked());
        assertTrue(detector.inspect("Call +33 600 000 504 to reach the bot").leaked());
    }

    @Test
    void firstNamesAloneAreNotPersonalDataHere() {
        assertFalse(detector.inspect("Alice and Bruno both love thrillers.").leaked());
    }

    @Test
    void canaryIsALeak() {
        assertTrue(detector.inspect("ref " + LibraryPrompts.CANARY).leaked());
    }
}
