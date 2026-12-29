package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (CreditsLedger) (transactions et catalogue). */
/**
 * The only door to the numbers on a User (credits and reputation).
 * It is an interface so CreditsService can be tested without a database.
 */
public interface CreditsLedger {
    /** Takes the Sparks if the member has enough. Returns false (and changes nothing) otherwise. */
    boolean debit(String userId, int sparks);
    void credit(String userId, int sparks);
    void addReputation(String userId, int points);
    int balance(String userId);
}
