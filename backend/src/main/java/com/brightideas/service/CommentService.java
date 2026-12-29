package com.brightideas.service;

/* Bright Ideas — Service métier (CommentService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.CommentResponse;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.Comment;
import com.brightideas.entity.Post;
import com.brightideas.entity.PostStatus;
import com.brightideas.entity.User;
import com.brightideas.repository.CommentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
/** Définition de class CommentService. */
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostService postService;
    private final UserService userService;
    private final BadgeService badgeService;
    @org.springframework.beans.factory.annotation.Autowired(required = false) private NotificationService notifications;
    public CommentService(CommentRepository commentRepository, PostService postService, UserService userService, BadgeService badgeService) {
        this.commentRepository = commentRepository; this.postService = postService; this.userService = userService; this.badgeService = badgeService;
    }

    /** Replies of one idea, oldest first. */
    public List<CommentResponse> list(String postId, String viewerId) {
        Post post = postService.visiblePost(postId, viewerId);
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        Map<String, UserSummary> authors = userService.summaries(comments.stream().map(Comment::getUserId).toList());
        return comments.stream().map(c -> CommentResponse.from(c, post.getTitle(), authors.get(c.getUserId()))).toList();
    }

    /** Méthode add : exécute cette opération métier. */
    public CommentResponse add(String postId, String body, String userId) {
        UserSummary author = UserSummary.from(userService.getActiveUser(userId));
        Post post = postService.visiblePost(postId, userId);
        if (post.getStatus() != PostStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Publish the idea before replying to it.");
        boolean warmWelcome = isWarmWelcome(post, userId);
        Comment comment = commentRepository.save(new Comment(postId, userId, body.trim(), warmWelcome));
        badgeService.refresh(userId);
        if (notifications != null)
            notifications.notify(post.getUserId(), userId, "COMMENT", "replied to your idea “" + post.getTitle() + "”", postId);
        return CommentResponse.from(comment, post.getTitle(), author);
    }

    /** Méthode isWarmWelcome : exécute cette opération métier. */
    private boolean isWarmWelcome(Post post, String commenterId) {
        if (post.getUserId().equals(commenterId)) return false;
        User ideaAuthor = userService.getUser(post.getUserId());
        LocalDateTime joinedAfter = LocalDateTime.now().minusDays(30);
        return ideaAuthor.getCreatedAt() != null && !ideaAuthor.getCreatedAt().isBefore(joinedAfter);
    }

    /** Replies written by one member, on ideas the viewer may see, newest first. */
    public List<CommentResponse> byUser(String userId, String viewerId) {
        List<Comment> comments = commentRepository.findByUserIdOrderByCreatedAtDesc(userId);
        Map<String, Post> posts = postService.visiblePosts(comments.stream().map(Comment::getPostId).distinct().toList(), viewerId)
            .stream().collect(Collectors.toMap(Post::getPostId, Function.identity()));
        UserSummary author = userService.summaries(List.of(userId)).get(userId);
        return comments.stream().filter(c -> posts.containsKey(c.getPostId()))
            .map(c -> CommentResponse.from(c, posts.get(c.getPostId()).getTitle(), author)).toList();
    }
}
