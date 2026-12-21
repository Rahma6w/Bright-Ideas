package com.brightideas.service;

import com.brightideas.dto.CommentResponse;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.Comment;
import com.brightideas.entity.Post;
import com.brightideas.entity.PostStatus;
import com.brightideas.repository.CommentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostService postService;
    private final UserService userService;
    public CommentService(CommentRepository commentRepository, PostService postService, UserService userService) {
        this.commentRepository = commentRepository; this.postService = postService; this.userService = userService;
    }

    /** Replies of one idea, oldest first. */
    public List<CommentResponse> list(String postId, String viewerId) {
        Post post = postService.visiblePost(postId, viewerId);
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        Map<String, UserSummary> authors = userService.summaries(comments.stream().map(Comment::getUserId).toList());
        return comments.stream().map(c -> CommentResponse.from(c, post.getTitle(), authors.get(c.getUserId()))).toList();
    }

    public CommentResponse add(String postId, String body, String userId) {
        UserSummary author = UserSummary.from(userService.getActiveUser(userId));
        Post post = postService.visiblePost(postId, userId);
        if (post.getStatus() != PostStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Publish the idea before replying to it.");
        Comment comment = commentRepository.save(new Comment(postId, userId, body.trim()));
        return CommentResponse.from(comment, post.getTitle(), author);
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
