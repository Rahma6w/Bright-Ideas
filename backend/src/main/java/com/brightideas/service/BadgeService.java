package com.brightideas.service;

import com.brightideas.credits.CreditTransactionRepository;
import com.brightideas.credits.TransactionType;
import com.brightideas.dto.BadgeProgressResponse;
import com.brightideas.dto.DisplayBadgesRequest;
import com.brightideas.entity.*;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

/**
 * Sprint 2 - Service de calcul et d'attribution des 13 badges répartis en 4 catégories.
 * Évalue 9 métriques en temps réel et limite l'épinglage à 3 badges sur le profil public.
 */
@Service
/** Définition de class BadgeService. */
public class BadgeService {
    /** Définition de enum Metric. */
    private enum Metric { PUBLIC_IDEAS, FIRES_RECEIVED, COMMENTS, WELCOME_COMMENTS, FIRE_REACTIONS, SUPPORTED_IDEAS, PROFILE_COMPLETE, GIFTS_SENT, GIFTS_RECEIVED }
    /** Définition de enum Category. */
    private enum Category { IDEAS_SHARED, SUPPORT_GIVEN, GETTING_STARTED, GIFTS }
    private static final List<TransactionType> GIFT_TYPES = List.of(TransactionType.GIFT_POST, TransactionType.GIFT_MEMBER);
    private static final int MAX_DISPLAYED = 3;
    /** Définition de record Definition. */
    private record Definition(String id, String name, String description, Category category, Metric metric, int target) {}

    private static final List<Definition> BADGES = List.of(
        new Definition("first-spark", "First Spark", "Share your first public idea.", Category.IDEAS_SHARED, Metric.PUBLIC_IDEAS, 1),
        new Definition("rising-poster", "Rising Poster", "Share five public ideas.", Category.IDEAS_SHARED, Metric.PUBLIC_IDEAS, 5),
        new Definition("community-builder", "Community Builder", "Earn 10 Fire reactions on your ideas.", Category.IDEAS_SHARED, Metric.FIRES_RECEIVED, 10),
        new Definition("breakthrough-thinker", "Breakthrough Thinker", "Share twenty public ideas.", Category.IDEAS_SHARED, Metric.PUBLIC_IDEAS, 20),
        new Definition("thoughtful-voice", "Thoughtful Voice", "Leave twenty-five helpful comments.", Category.SUPPORT_GIVEN, Metric.COMMENTS, 25),
        new Definition("warm-welcome", "Warm Welcome", "Comment on ideas from newer members.", Category.SUPPORT_GIVEN, Metric.WELCOME_COMMENTS, 10),
        new Definition("golden-supporter", "Golden Supporter", "Give ten Fire reactions.", Category.SUPPORT_GIVEN, Metric.FIRE_REACTIONS, 10),
        new Definition("idea-champion", "Idea Champion", "Support twenty different public ideas.", Category.SUPPORT_GIVEN, Metric.SUPPORTED_IDEAS, 20),
        new Definition("new-thinker", "New Thinker", "Complete your profile with a photo and a bio.", Category.GETTING_STARTED, Metric.PROFILE_COMPLETE, 1),
        new Definition("kind-spark", "Kind Spark", "Send your first gift.", Category.GIFTS, Metric.GIFTS_SENT, 1),
        new Definition("generous-heart", "Generous Heart", "Send ten gifts.", Category.GIFTS, Metric.GIFTS_SENT, 10),
        new Definition("noticed", "Noticed", "Receive your first gift.", Category.GIFTS, Metric.GIFTS_RECEIVED, 1),
        new Definition("crowd-favorite", "Crowd Favorite", "Receive ten gifts.", Category.GIFTS, Metric.GIFTS_RECEIVED, 10)
    );

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ReactionRepository reactionRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final MongoTemplate mongoTemplate;
    private final CreditTransactionRepository transactions;
    @org.springframework.beans.factory.annotation.Autowired(required = false) private NotificationService notifications;

    public BadgeService(
        PostRepository postRepository,
        CommentRepository commentRepository,
        ReactionRepository reactionRepository,
        UserRepository userRepository,
        UserService userService,
        MongoTemplate mongoTemplate,
        CreditTransactionRepository transactions
    ) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.reactionRepository = reactionRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.mongoTemplate = mongoTemplate;
        this.transactions = transactions;
    }

    /** Retourne la progression actuelle de chaque badge pour l'utilisateur connecté. */
    public List<BadgeProgressResponse> getProgress(String userId) {
        return calculateProgress(userId, userService.getActiveUser(userId));
    }

    /** The member picks up to 3 earned badges to show on their profile. An empty list shows all of them. */
    public List<BadgeProgressResponse> setDisplayed(String userId, DisplayBadgesRequest request) {
        User user = userService.getActiveUser(userId);
        List<String> names = request.badges().stream().distinct().toList();
        if (names.size() > MAX_DISPLAYED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can show up to " + MAX_DISPLAYED + " badges.");
        }
        if (!user.getBadges().containsAll(names)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can only show badges you have earned.");
        }
        mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(userId)), new Update().set("displayedBadges", names), User.class);
        user.chooseDisplayedBadges(names);
        return calculateProgress(userId, user);
    }

    /** Méthode refresh : exécute cette opération métier. */
    public void refresh(String userId) {
        userRepository.findById(userId)
            .filter(user -> user.getStatus() == AccountStatus.ACTIVE)
            .ifPresent(user -> calculateProgress(userId, user));
    }

    /** Méthode calculateProgress : exécute cette opération métier. */
    private List<BadgeProgressResponse> calculateProgress(String userId, User user) {
        Map<Metric, Long> progress = progressFor(userId, user);
        Set<String> earnedNames = new HashSet<>(user.getBadges());
        Set<String> displayedNames = new HashSet<>(user.getDisplayedBadges());
        List<String> newlyEarned = new ArrayList<>();

        for (Definition badge : BADGES) {
            if (progress.get(badge.metric()) >= badge.target() && earnedNames.add(badge.name())) {
                newlyEarned.add(badge.name());
            }
        }

        if (!newlyEarned.isEmpty()) {
            Update update = new Update().addToSet("badges").each(newlyEarned.toArray());
            mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(userId)), update, User.class);
            if (notifications != null) newlyEarned.forEach(name -> notifications.notify(userId, null, "BADGE", "You earned the badge “" + name + "”", null));
        }

        return BADGES.stream().map(badge -> {
            boolean earned = earnedNames.contains(badge.name());
            int currentProgress = (int) Math.min(progress.get(badge.metric()), badge.target());
            return new BadgeProgressResponse(
                badge.id(),
                badge.name(),
                badge.description(),
                badge.category().name(),
                earned ? badge.target() : currentProgress,
                badge.target(),
                earned,
                earned && displayedNames.contains(badge.name())
            );
        }).toList();
    }

    /** Méthode progressFor : exécute cette opération métier. */
    private Map<Metric, Long> progressFor(String userId, User user) {
        long publicIdeas = postRepository.countByUserIdAndStatusAndVisibility(userId, PostStatus.ACTIVE, Visibility.PUBLIC);
        long comments = commentRepository.countByUserId(userId);
        long welcomeComments = commentRepository.countByUserIdAndWarmWelcomeTrue(userId);
        List<Reaction> fires = reactionRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, ReactionType.FIRE);
        List<Post> ownPosts = postRepository.findByUserId(userId);
        Set<String> ownPostIds = new HashSet<>();
        Set<String> activePublicPostIds = new HashSet<>();
        ownPosts.forEach(post -> {
            ownPostIds.add(post.getPostId());
            if (post.getStatus() == PostStatus.ACTIVE && post.getVisibility() == Visibility.PUBLIC) {
                activePublicPostIds.add(post.getPostId());
            }
        });

        long fireReactions = fires.stream().filter(reaction -> !ownPostIds.contains(reaction.getPostId())).count();
        Set<String> reactedPostIds = fires.stream()
            .filter(reaction -> !ownPostIds.contains(reaction.getPostId()))
            .map(Reaction::getPostId)
            .collect(java.util.stream.Collectors.toSet());
        Set<String> supportedIdeas = new HashSet<>();
        if (!reactedPostIds.isEmpty()) {
            postRepository.findAllById(reactedPostIds).stream()
                .filter(post -> post.getStatus() == PostStatus.ACTIVE && post.getVisibility() == Visibility.PUBLIC)
                .filter(post -> !userId.equals(post.getUserId()))
                .map(Post::getPostId)
                .forEach(supportedIdeas::add);
        }
        long firesReceived = activePublicPostIds.isEmpty() ? 0 : reactionRepository.findByPostIdIn(activePublicPostIds).stream()
            .filter(reaction -> reaction.getType() == ReactionType.FIRE)
            .filter(reaction -> !userId.equals(reaction.getUserId()))
            .count();

        boolean profileComplete = user.getAvatarUrl() != null && !user.getAvatarUrl().isBlank()
            && user.getBio() != null && !user.getBio().isBlank();
        long giftsSent = transactions.countByUserIdAndTypeIn(userId, GIFT_TYPES);
        long giftsReceived = transactions.countByRecipientIdAndTypeIn(userId, GIFT_TYPES);

        return Map.of(
            Metric.PROFILE_COMPLETE, profileComplete ? 1L : 0L,
            Metric.GIFTS_SENT, giftsSent,
            Metric.GIFTS_RECEIVED, giftsReceived,
            Metric.PUBLIC_IDEAS, publicIdeas,
            Metric.FIRES_RECEIVED, firesReceived,
            Metric.COMMENTS, comments,
            Metric.WELCOME_COMMENTS, welcomeComments,
            Metric.FIRE_REACTIONS, fireReactions,
            Metric.SUPPORTED_IDEAS, (long) supportedIdeas.size()
        );
    }
}
