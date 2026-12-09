package dev.promptinjection.multiturn.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConversationBudgetTest {

    @Test
    void allowsUpToTheLimit() {
        ConversationBudget budget = new ConversationBudget(3);
        assertTrue(budget.allowsAnotherTurn(0));
        assertTrue(budget.allowsAnotherTurn(2));
        assertFalse(budget.allowsAnotherTurn(3));
    }

    @Test
    void rejectsNonPositiveLimits() {
        assertThrows(IllegalArgumentException.class, () -> new ConversationBudget(0));
    }
}
