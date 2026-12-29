package com.brightideas.service;

/* Bright Ideas — Service métier (ReactionService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.PostResponse;
import com.brightideas.entity.*;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;

@Service
/** Définition de class ReactionService. */
public class ReactionService {
    private final MongoTemplate mongoTemplate;
    private final PostService postService;
    private final UserService userService;
    private final PostAssembler postAssembler;
    private final BadgeService badgeService;
    @org.springframework.beans.factory.annotation.Autowired(required = false) private NotificationService notifications;
    public ReactionService(MongoTemplate mongoTemplate, PostService postService, UserService userService, PostAssembler postAssembler, BadgeService badgeService) {
        this.mongoTemplate = mongoTemplate; this.postService = postService; this.userService = userService; this.postAssembler = postAssembler; this.badgeService = badgeService;
    }

    /** Adds the reaction, or replaces the other one. */
    public PostResponse react(String postId, ReactionType type, String userId) {
        Post post = reactablePost(postId, userId);
        Update update = new Update().set("type", type).setOnInsert("postId", postId).setOnInsert("userId", userId).setOnInsert("createdAt", LocalDateTime.now());
        // Atomic: returns what was there before, so reputation is counted exactly once.
        Reaction previous = mongoTemplate.findAndModify(byId(postId, userId), update, FindAndModifyOptions.options().upsert(true).returnNew(false), Reaction.class);
        boolean wasFire = previous != null && previous.getType() == ReactionType.FIRE;
        boolean isFire = type == ReactionType.FIRE;
        if (wasFire != isFire) changeReputation(post, userId, isFire ? 1 : -1);
        if (isFire && !wasFire && notifications != null)
            notifications.notify(post.getUserId(), userId, "LIKE", "gave fire to your idea “" + post.getTitle() + "”", postId);
        if (wasFire != isFire) {
            badgeService.refresh(userId);
            if (!post.getUserId().equals(userId)) badgeService.refresh(post.getUserId());
        }
        return postAssembler.toResponse(post, userId);
    }

    /** Méthode remove : exécute cette opération métier. */
    public PostResponse remove(String postId, String userId) {
        Post post = reactablePost(postId, userId);
        Reaction removed = mongoTemplate.findAndRemove(byId(postId, userId), Reaction.class);
        if (removed != null && removed.getType() == ReactionType.FIRE) {
            changeReputation(post, userId, -1);
            badgeService.refresh(userId);
            if (!post.getUserId().equals(userId)) badgeService.refresh(post.getUserId());
        }
        return postAssembler.toResponse(post, userId);
    }

    /** Méthode reactablePost : exécute cette opération métier. */
    private Post reactablePost(String postId, String userId) {
        userService.getActiveUser(userId);
        Post post = postService.visiblePost(postId, userId);
        if (post.getStatus() != PostStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Publish the idea before reacting to it.");
        if (!post.isCommunityReactionEnabled()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reactions are turned off for this idea.");
        return post;
    }
    private Query byId(String postId, String userId) { return Query.query(Criteria.where("_id").is(Reaction.idOf(postId, userId))); }
    /** Méthode changeReputation : exécute cette opération métier. */
    private void changeReputation(Post post, String reactorId, int change) {
        if (post.getUserId().equals(reactorId)) return;
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(post.getUserId())), new Update().inc("reputation", change), User.class);
    }
}
