package com.ideaworkshop.auth.user;

/** État d'un compte enregistré. Un compte suspendu ne peut plus ouvrir de session. */
public enum AccountStatus {
    ACTIVE,
    SUSPENDED
}
