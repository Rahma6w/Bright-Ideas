package com.ideaworkshop.auth.admin;

/**
 * CONTRAT avec le module des publications (Mariem / Rahma).
 *
 * Le projet reçu ne contient aucun modèle de publication : l'administration lit donc la collection
 * des publications comme des documents MongoDB génériques, avec les noms de champs ci-dessous.
 * Si leur modèle utilise d'autres noms, ce fichier est le SEUL à adapter.
 * Le nom de la collection se règle avec la propriété app.admin.publications-collection (défaut : posts).
 *
 * Champs lus : title, description, category, visibility, author_id, created_at, updated_at.
 * Champs écrits par la modération (et seulement ceux-là) : hidden, hidden_at, hidden_by.
 * Le propriétaire (author_id), le contenu et les dates de l'auteur ne sont jamais modifiés.
 */
final class PublicationFields {

    static final String ID = "_id";
    static final String TITLE = "title";
    static final String DESCRIPTION = "description";
    static final String CATEGORY = "category";
    static final String VISIBILITY = "visibility";
    static final String AUTHOR_ID = "author_id";
    static final String CREATED_AT = "created_at";
    static final String UPDATED_AT = "updated_at";

    // Champs de modération, ajoutés par l'administration.
    static final String HIDDEN = "hidden";
    static final String HIDDEN_AT = "hidden_at";
    static final String HIDDEN_BY = "hidden_by";

    private PublicationFields() {
    }
}
