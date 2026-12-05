package com.ideaworkshop.auth.passwordreset;

/** Publié une fois le token enregistré ; déclenche l'envoi du lien. */
public record ResetRequested(String email, String link) {
}
