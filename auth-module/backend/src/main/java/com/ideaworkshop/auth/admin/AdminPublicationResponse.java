package com.ideaworkshop.auth.admin;

import java.time.Instant;

/**
 * Publication vue par un administrateur. authorName vaut null si le compte de l'auteur n'existe plus.
 * Dans une liste, description est un résumé ; dans le détail, c'est le texte complet.
 */
public record AdminPublicationResponse(String id, String title, String description, String category,
                                       String visibility, String authorId, String authorName,
                                       Instant createdAt, Instant updatedAt, boolean hidden,
                                       Instant hiddenAt) {
}
