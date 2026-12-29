package com.brightideas.service;

/* Bright Ideas — Service métier (RealisationService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.GroupRequest;
import com.brightideas.dto.RealisationResponse;
import com.brightideas.entity.Post;
import com.brightideas.entity.PostStatus;
import com.brightideas.entity.Realisation;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.RealisationRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/** "Realise an idea": the author of a published idea gathers a team, which gets its own group conversation. */
@Service
/** Définition de class RealisationService. */
public class RealisationService {
    private final RealisationRepository realisations; private final PostRepository posts; private final MessagingService messaging;

    @org.springframework.beans.factory.annotation.Autowired(required = false) private NotificationService notifications;
    public RealisationService(RealisationRepository realisations, PostRepository posts, MessagingService messaging) {
        this.realisations = realisations; this.posts = posts; this.messaging = messaging;
    }

    /** Méthode start : exécute cette opération métier. */
    public RealisationResponse start(String postId, String userId, List<String> memberIds) {
        Post post = ownPost(postId, userId);
        if (post.getStatus() != PostStatus.ACTIVE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Publish the idea before building it with a team.");
        if (realisations.findByPostId(postId).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This idea already has a team.");
        String title = "Team: " + post.getTitle();
        if (title.length() > 60) title = title.substring(0, 59) + "…";
        String conversationId = messaging.createGroup(userId, new GroupRequest(title, memberIds), 2).conversationId();
        try {
            RealisationResponse result = RealisationResponse.from(realisations.save(new Realisation(postId, userId, conversationId)));
            if (notifications != null && memberIds != null)
                memberIds.forEach(member -> notifications.notify(member, userId, "TEAM", "invited you to build “" + post.getTitle() + "” together", postId));
            return result;
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This idea already has a team.");
        }
    }

    /** The author sees it, and so does every member of the team. */
    public RealisationResponse get(String postId, String userId) {
        Realisation realisation = realisations.findByPostId(postId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No team yet."));
        boolean author = realisation.getOwnerId().equals(userId);
        if (!author && !messaging.isMember(realisation.getConversationId(), userId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No team yet.");
        return RealisationResponse.from(realisation);
    }

    /** Méthode complete : exécute cette opération métier. */
    public RealisationResponse complete(String postId, String userId) {
        ownPost(postId, userId);
        Realisation realisation = realisations.findByPostId(postId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No team yet."));
        realisation.complete();
        return RealisationResponse.from(realisations.save(realisation));
    }

    /** Méthode ownPost : exécute cette opération métier. */
    private Post ownPost(String postId, String userId) {
        return posts.findById(postId).filter(p -> p.getUserId().equals(userId))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Idea not found."));
    }
}
