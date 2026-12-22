package com.ideaworkshop.auth.account;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DeletionConfirmationTest {

    @Test
    void acceptsTheWordWhateverTheCaseAndSpaces() {
        assertTrue(DeletionConfirmation.matches("DELETE"));
        assertTrue(DeletionConfirmation.matches("  delete "));
    }

    @Test
    void refusesAnythingElse() {
        assertFalse(DeletionConfirmation.matches(null));
        assertFalse(DeletionConfirmation.matches(""));
        assertFalse(DeletionConfirmation.matches("DELET"));
        assertFalse(DeletionConfirmation.matches("DELETE ME"));
    }
}
