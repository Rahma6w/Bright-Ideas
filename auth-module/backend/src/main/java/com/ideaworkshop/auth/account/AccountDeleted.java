package com.ideaworkshop.auth.account;

/**
 * Publié après la suppression d'un compte. Les autres modules (publications, crédits, messages)
 * peuvent l'écouter avec @EventListener pour nettoyer ou anonymiser leurs propres données.
 * Seul l'identifiant est transmis : aucune donnée personnelle.
 */
public record AccountDeleted(String userId) {
}
