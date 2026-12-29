package com.brightideas.service;

/* Bright Ideas — Service métier (PostAssembler) implémentant les règles applicatives et validations. */
import com.brightideas.credits.GiftBoosts;
import com.brightideas.dto.PostResponse;
import com.brightideas.dto.ReactionCounts;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.Post;
import com.brightideas.entity.SavedPost;
import com.brightideas.repository.SavedPostRepository;
import org.springframework.stereotype.Component;
import java.util.*;

/** Turns posts into API responses with a fixed number of database queries per page. */
@Component
/** Définition de class PostAssembler. */
public class PostAssembler {
    private final UserService userService;
    private final PostStats postStats;
    private final SavedPostRepository savedPostRepository;
    private final GiftBoosts giftBoosts;
    public PostAssembler(UserService userService, PostStats postStats, SavedPostRepository savedPostRepository, GiftBoosts giftBoosts) {
        this.userService = userService; this.postStats = postStats; this.savedPostRepository = savedPostRepository; this.giftBoosts = giftBoosts;
    }

    public PostResponse toResponse(Post post, String viewerId) { return toResponses(List.of(post), viewerId).get(0); }

    /** Méthode toResponses : exécute cette opération métier. */
    public List<PostResponse> toResponses(List<Post> posts, String viewerId) {
        if (posts.isEmpty()) return List.of();
        List<String> postIds = posts.stream().map(Post::getPostId).toList();
        Map<String, UserSummary> authors = userService.summaries(posts.stream().map(Post::getUserId).toList());
        Map<String, PostStats.Stats> stats = postStats.of(postIds, viewerId);
        Map<String, GiftBoosts.Summary> gifts = giftBoosts.summaries(postIds);
        Set<String> saved = new HashSet<>();
        if (viewerId != null) {
            savedPostRepository.findAllById(postIds.stream().map(postId -> SavedPost.idOf(viewerId, postId)).toList())
                .forEach(item -> saved.add(item.getPostId()));
        }
        return posts.stream().map(post -> {
            PostStats.Stats s = stats.getOrDefault(post.getPostId(), PostStats.Stats.NONE);
            return PostResponse.from(post, authors.get(post.getUserId()), new ReactionCounts(s.fire(), s.ice()), s.replies(), s.viewerReaction(), saved.contains(post.getPostId()),
                gifts.getOrDefault(post.getPostId(), GiftBoosts.Summary.NONE).counts(), gifts.getOrDefault(post.getPostId(), GiftBoosts.Summary.NONE).boost());
        }).toList();
    }
}
