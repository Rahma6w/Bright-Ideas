package com.ideaworkshop.auth.account;

import java.util.Locale;

/** Mot à saisir pour confirmer la suppression de son compte. */
final class DeletionConfirmation {

    static final String WORD = "DELETE";

    private DeletionConfirmation() {
    }

    static boolean matches(String typed) {
        return typed != null && typed.trim().toUpperCase(Locale.ROOT).equals(WORD);
    }
}
