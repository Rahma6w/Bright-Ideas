package com.ideaworkshop.auth.account;

import com.ideaworkshop.auth.error.ApiException;
import com.ideaworkshop.auth.security.AuthPrincipal;
import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Suppression de son propre compte : vérification du mot de passe et de la confirmation. */
@Service
public class AccountDeletionService {

    private static final String RESET_TOKENS = "password_reset_tokens";

    private final UserRepository users;
    private final MongoTemplate mongo;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;

    public AccountDeletionService(UserRepository users, MongoTemplate mongo,
                                  PasswordEncoder passwordEncoder, ApplicationEventPublisher events) {
        this.users = users;
        this.mongo = mongo;
        this.passwordEncoder = passwordEncoder;
        this.events = events;
    }

    public void delete(AuthPrincipal principal, DeleteAccountRequest request) {
        if (principal.isGuest()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You don't have permission to do this.");
        }
        User user = users.findById(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        if (user.getRole() == Role.ADMIN) {
            throw new ApiException(HttpStatus.CONFLICT, "Administrator accounts can't be deleted here.");
        }
        if (!DeletionConfirmation.matches(request.confirmation())) {
            String message = "Type " + DeletionConfirmation.WORD + " to confirm.";
            throw new ApiException(HttpStatus.BAD_REQUEST, message, Map.of("confirmation", message));
        }
        if (!passwordMatches(request.password(), user)) {
            String message = "Incorrect password.";
            throw new ApiException(HttpStatus.BAD_REQUEST, message, Map.of("password", message));
        }

        // Le token de réinitialisation d'abord : si une étape échoue, le compte reste intact
        // et l'utilisateur peut réessayer. (Un token orphelin serait de toute façon refusé.)
        mongo.remove(Query.query(Criteria.where("_id").in(idForms(user.getId()))), RESET_TOKENS);
        users.deleteById(user.getId());
        events.publishEvent(new AccountDeleted(user.getId()));
    }

    /**
     * MongoDB enregistre un identifiant de 24 caractères hexadécimaux sous forme d'ObjectId.
     * La collection est ici adressée par son nom (la classe du token n'est pas visible depuis ce
     * paquet) : on cherche donc les deux formes pour être sûr de supprimer le token.
     */
    private static List<Object> idForms(String id) {
        List<Object> forms = new ArrayList<>();
        forms.add(id);
        if (ObjectId.isValid(id)) {
            forms.add(new ObjectId(id));
        }
        return forms;
    }

    private boolean passwordMatches(String password, User user) {
        // bcrypt ne lit que 72 octets : au-delà, le mot de passe ne peut pas être le bon.
        return password.getBytes(StandardCharsets.UTF_8).length <= 72
                && passwordEncoder.matches(password, user.getPasswordHash());
    }
}
