package com.ideaworkshop.auth.admin;

/** Résumé d'un texte long pour les listes. */
final class Excerpt {

    private Excerpt() {
    }

    static String of(String text, int maxLength) {
        if (text == null) {
            return null;
        }
        String clean = text.strip();
        if (clean.length() <= maxLength) {
            return clean;
        }
        return clean.substring(0, maxLength).stripTrailing() + "…";
    }
}
