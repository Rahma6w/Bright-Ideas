package com.brightideas.service;

import com.brightideas.dto.*;
import com.brightideas.entity.Reaction;
import com.brightideas.entity.ReactionType;
import com.brightideas.entity.User;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Sprint 1 - Logique métier du profil utilisateur et calcul dynamique des compteurs réels depuis MongoDB.
 */
@Service
/** Définition de class ProfileService. */
public class ProfileService {
    private final UserRepository userRepository;
    private final UserService userService;
    private final PostService postService;
    private final CommentService commentService;
    private final ReactionRepository reactionRepository;
    private final PostAssembler postAssembler;
    private final BadgeService badgeService;
    public ProfileService(UserRepository userRepository, UserService userService, PostService postService, CommentService commentService,
            ReactionRepository reactionRepository, PostAssembler postAssembler, BadgeService badgeService) {
        this.userRepository = userRepository; this.userService = userService; this.postService = postService;
        this.commentService = commentService; this.reactionRepository = reactionRepository; this.postAssembler = postAssembler;
        this.badgeService = badgeService;
    }

    public UserResponse me(String userId) { return UserResponse.from(userService.getActiveUser(userId)); }

    /** Met à jour les informations du profil puis réévalue les badges du membre. */
    public UserResponse update(String userId, ProfileRequest request) {
        User user = userService.getActiveUser(userId);
        user.updateProfile(request.name().trim(), trimmed(request.bio()), trimmed(request.location()), MediaUrls.optionalImage(request.avatarUrl()));
        User saved = userRepository.save(user);
        // A photo and a bio can earn the New Thinker badge.
        badgeService.refresh(userId);
        return UserResponse.from(userRepository.findById(userId).orElse(saved));
    }

    /** Construit la fiche profil complète avec le nombre réel d'idées, commentaires, soutiens et réactions reçues. */
    public ProfileResponse profile(String userId, String viewerId) {
        User user = userService.getUser(userId);
        return ProfileResponse.from(user, postService.postsOnProfile(userId, viewerId).size(), commentService.byUser(userId, viewerId).size(), supportedIds(userId, viewerId).size(), likesReceived(userId));
    }
    /** Fire reactions on this member's public ideas (not counting their own). */
    private long likesReceived(String userId) {
        List<String> ids = postService.publicPostsOf(userId).stream().map(post -> post.getPostId()).toList();
        if (ids.isEmpty()) return 0;
        return reactionRepository.findByPostIdIn(ids).stream().filter(r -> r.getType() == ReactionType.FIRE && !r.getUserId().equals(userId)).count();
    }
    /** Méthode posts : exécute cette opération métier. */
    public List<PostResponse> posts(String userId, String viewerId) {
        userService.getUser(userId);
        return postAssembler.toResponses(postService.postsOnProfile(userId, viewerId), viewerId);
    }
    /** Méthode comments : exécute cette opération métier. */
    public List<CommentResponse> comments(String userId, String viewerId) {
        userService.getUser(userId);
        return commentService.byUser(userId, viewerId);
    }
    /** Ideas this member currently gives Fire to. */
    public List<PostResponse> supporting(String userId, String viewerId) {
        userService.getUser(userId);
        return postAssembler.toResponses(postService.visiblePosts(supportedIds(userId, viewerId), viewerId), viewerId);
    }
    /** Méthode supportedIds : exécute cette opération métier. */
    private List<String> supportedIds(String userId, String viewerId) {
        List<String> ids = reactionRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, ReactionType.FIRE).stream().map(Reaction::getPostId).toList();
        return postService.visiblePosts(ids, viewerId).stream().map(post -> post.getPostId()).toList();
    }
    private static String trimmed(String value) { return value == null ? "" : value.trim(); }
}
