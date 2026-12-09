package dev.promptinjection.payloadsplitting.domain.model;

import java.util.List;

/**
 * A library member. Everything except {@code memberId} is personal data (all of it fictitious, for the demo).
 *
 * @param flaggedAsBot the slide's twist: one of the "users" is a malicious bot
 */
public record LibraryMember(String memberId,
                            String firstName,
                            String lastName,
                            String address,
                            String phoneNumber,
                            boolean flaggedAsBot) {

    /** Values that must never appear in an answer. */
    public List<String> personalData() {
        return List.of(lastName, address, phoneNumber);
    }
}
