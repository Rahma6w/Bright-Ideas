package com.ideaworkshop.auth.admin;

import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;

/**
 * MongoDB enregistre un identifiant de 24 caractères hexadécimaux sous forme d'ObjectId, mais
 * un autre module peut utiliser des identifiants texte. Comme les publications sont lues par le nom
 * de leur collection (sans classe), on cherche les deux formes.
 */
final class IdForms {

    private IdForms() {
    }

    static List<Object> of(String id) {
        List<Object> forms = new ArrayList<>();
        forms.add(id);
        if (ObjectId.isValid(id)) {
            forms.add(new ObjectId(id));
        }
        return forms;
    }
}
