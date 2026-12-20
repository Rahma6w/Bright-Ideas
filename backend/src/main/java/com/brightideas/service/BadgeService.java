package com.brightideas.service;

import com.brightideas.dto.BadgeProgressResponse;
import com.brightideas.entity.*;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BadgeService {
    private enum Metric { PUBLIC_IDEAS, FIRES_RECEIVED, COMMENTS, WELCOME_COMMENTS, FIRE_REACTIONS, SUPPORTED_IDEAS }
    private enum Category { IDEAS_SHARED, SUPPORT_GIVEN }
    private record Definition(String id, String name, String description, Category category, Metric metric, int target) {}

    private static final List<Definition> BADGES = List.of(
        new Definition("first-spark", "First Spark", "Share your first public idea.", Category.IDEAS_SHARED, Metric.PUBLIC_IDEAS, 1),
        new Definition("rising-poster", "Rising Poster", "Share five public ideas.", Category.IDEAS_SHARED, Metric.PUBLIC_IDEAS, 5),
        new Definition("community-builder", "Community Builder", "Earn 10 Fire reactions on your ideas.", Category.IDEAS_SHARED, Metric.FIRES_RECEIVED, 10),
        new Definition("breakthrough-thinker", "Breakthrough Thinker", "Share twenty public ideas.", Category.IDEAS_SHARED, Metric.PUBLIC_IDEAS, 20),
        new Definition("thoughtful-voice", "Thoughtful Voice", "Leave twenty-five helpful comments.", Category.SUPPORT_GIVEN, Metric.COMMENTS, 25),
        new Definition("warm-welcome", "Warm Welcome", "Comment on ideas from newer members.", Category.SUPPORT_GIVEN, Metric.WELCOME_COMMENTS, 10),
        new Definition("golden-supporter", "Golden Supporter", "Give ten Fire reactions.", Category.SUPPORT_GIVEN, Metric.FIRE_REACTIONS, 10),
        new Definition("idea-champion", "Idea Champion", "Support twenty different public ideas.", Category.SUPPORT_GIVEN, Metric.SUPPORTED_IDEAS, 20)
    );

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ReactionRepository reactionRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final MongoTemplate mongoTemplate;

    public BadgeService(
        PostRepository postRepository,
        CommentRepository commentRepository,
        ReactionRepository reactionRepository,
        UserRepository userRepository,
        UserService userService,
        MongoTemplate mongoTemplate
    ) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.reactionRepository = reactionRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.mongoTemplate = mongoTemplate;
    }

    public List<BadgeProgressResponse> getProgress(String userId) {
        return calculateProgress(userId, userService.getActiveUser(userId));
    }

    public void refresh(String userId) {
        userRepository.findById(userId)
            .filter(user -> user.getStatus() == AccountStatus.ACTIVE)
            .ifPresent(user -> calculateProgress(userId, user));
    }

    private List<BadgeProgressResponse> calculateProgress(String userId, User user) {
        Map<Metric, Long> progress = progressFor(userId);
        Set<String> earnedNames = new HashSet<>(user.getBadges());
        List<String> newlyEarned = new ArrayList<>();

        for (Definition badge : BADGES) {
            if (progress.get(badge.metric()) >= badge.target() && earnedNames.add(badge.name())) {
                newlyEarned.add(badge.name());
            }
        }

        if (!newlyEarned.isEmpty()) {
            Update update = new Update().addToSet("badges").each(newlyEarned.toArray());
            mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(userId)), update, User.class);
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
                earned
            );
        }).toList();
    }

    private Map<Metric, Long> progressFor(String userId) {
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

        return Map.of(
            Metric.PUBLIC_IDEAS, publicIdeas,
            Metric.FIRES_RECEIVED, firesReceived,
            Metric.COMMENTS, comments,
            Metric.WELCOME_COMMENTS, welcomeComments,
            Metric.FIRE_REACTIONS, fireReactions,
            Metric.SUPPORTED_IDEAS, (long) supportedIdeas.size()
        );
    }
}
