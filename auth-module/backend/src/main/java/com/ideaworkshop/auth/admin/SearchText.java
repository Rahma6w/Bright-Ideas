package com.ideaworkshop.auth.admin;

/** Prépare le texte saisi dans la barre de recherche pour une expression régulière MongoDB. */
final class SearchText {

    private SearchText() {
    }

    /** Neutralise les caractères spéciaux : "a.b+" cherche exactement "a.b+" et non une expression. */
    static String escape(String text) {
        return text.trim().replaceAll("[\\\\.^$|?*+()\\[\\]{}]", "\\\\$0");
    }
}
