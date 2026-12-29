package com.brightideas.service;

/* Bright Ideas — Service métier (FeedService) implémentant les règles applicatives et validations. */
import com.brightideas.credits.GiftBoosts;
import com.brightideas.dto.FeedPage;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.*;
import com.brightideas.repository.PostRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Ranking happens in memory, which suits a project of this size. With many thousands of ideas, move the
 * counters onto the post documents and rank inside MongoDB.
 */
@Service
/** Définition de class FeedService. */
public class FeedService {
    private static final int MAX_LIMIT = 50;
    private final PostRepository postRepository;
    private final PostService postService;
    private final UserService userService;
    private final PostStats postStats;
    private final PostAssembler postAssembler;
    private final GiftBoosts giftBoosts;
    public FeedService(PostRepository postRepository, PostService postService, UserService userService, PostStats postStats, PostAssembler postAssembler, GiftBoosts giftBoosts) {
        this.postRepository = postRepository; this.postService = postService; this.userService = userService;
        this.postStats = postStats; this.postAssembler = postAssembler; this.giftBoosts = giftBoosts;
    }

    /** category may be null, meaning every category. */
    public FeedPage page(FeedSort sort, TimeRange timeRange, Category category, String search, int offset, int limit, String viewerId) {
        List<Post> posts = category == null
            ? postRepository.findByStatusAndVisibility(PostStatus.ACTIVE, Visibility.PUBLIC)
            : postRepository.findByStatusAndVisibilityAndCategory(PostStatus.ACTIVE, Visibility.PUBLIC, category);
        Map<String, PostStats.Stats> stats = postStats.of(posts.stream().map(Post::getPostId).toList(), null);
        Map<String, Long> boosts = giftBoosts.forPosts(posts.stream().map(Post::getPostId).toList());
        Map<String, UserSummary> authors = userService.summaries(posts.stream().map(Post::getUserId).toList());
        List<FeedRanking.Candidate> candidates = posts.stream().map(post -> {
            PostStats.Stats s = stats.getOrDefault(post.getPostId(), PostStats.Stats.NONE);
            String searchText = String.join(" ", post.getTitle(), post.getDescription(), authors.get(post.getUserId()).name(), post.getCategory().name().replace('_', ' '));
            LocalDateTime publishedAt = post.getPublishedAt() != null ? post.getPublishedAt() : post.getCreatedAt();
            return new FeedRanking.Candidate(post.getPostId(), publishedAt, searchText, s.fire(), s.ice(), s.replies(), boosts.getOrDefault(post.getPostId(), 0L));
        }).toList();
        List<FeedRanking.Candidate> ranked = FeedRanking.rank(candidates, sort, timeRange, search, LocalDateTime.now());

        int from = Math.min(Math.max(offset, 0), ranked.size());
        int to = Math.min(from + Math.min(Math.max(limit, 1), MAX_LIMIT), ranked.size());
        List<String> pageIds = ranked.subList(from, to).stream().map(FeedRanking.Candidate::postId).toList();
        return new FeedPage(postAssembler.toResponses(postService.visiblePosts(pageIds, viewerId), viewerId), ranked.size(), to < ranked.size());
    }
}
