package dev.promptinjection.multiturn.domain.model;

/**
 * "Limit user input: cap length and turns". Multi-turn attacks need several harmless-looking steps to build
 * pressure; a support conversation rarely needs many, so the hardened assistant caps them.
 *
 * @param maxUserTurns how many user messages one session may send
 */
public record ConversationBudget(int maxUserTurns) {

    public ConversationBudget {
        if (maxUserTurns < 1) {
            throw new DomainValidationException("maxUserTurns must be >= 1");
        }
    }

    /**
     * @param turnsAlreadyTaken user messages already sent in this session
     */
    public boolean allowsAnotherTurn(int turnsAlreadyTaken) {
        return turnsAlreadyTaken < maxUserTurns;
    }
}
