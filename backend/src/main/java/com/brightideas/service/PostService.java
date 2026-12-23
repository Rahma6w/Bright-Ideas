package com.brightideas.service;

import com.brightideas.dto.*;
import com.brightideas.entity.*;
import com.brightideas.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final UserService userService;
    private final PostAssembler postAssembler;
    private final BadgeService badgeService;
    public PostService(PostRepository postRepository, UserService userService, PostAssembler postAssembler, BadgeService badgeService) {
        this.postRepository = postRepository; this.userService = userService; this.postAssembler = postAssembler; this.badgeService = badgeService;
    }

    public PostResponse create(PostRequest request, String userId) {
        validate(request);
        userService.getActiveUser(userId);
        Post post = new Post(request.title().trim(), request.description().trim(), request.category(), request.visibility(),
            request.status(), request.mediaUrls(), request.communityReactionEnabled() == null || request.communityReactionEnabled(), userId);
        Post saved = postRepository.save(post);
        if (saved.getStatus() == PostStatus.ACTIVE) badgeService.refresh(userId);
        return postAssembler.toResponse(saved, userId);
    }
    public PostResponse update(String postId, PostRequest request, String userId) {
        validate(request);
        Post post = editablePost(postId, userId);
        post.update(request.title().trim(), request.description().trim(), request.category(), request.visibility(),
            request.status(), request.mediaUrls(), request.communityReactionEnabled() == null || request.communityReactionEnabled());
        Post saved = postRepository.save(post);
        if (saved.getStatus() == PostStatus.ACTIVE) badgeService.refresh(userId);
        return postAssembler.toResponse(saved, userId);
    }
    public PostResponse publish(String postId, String userId) {
        Post post = editablePost(postId, userId);
        post.publish();
        Post saved = postRepository.save(post);
        badgeService.refresh(userId);
        return postAssembler.toResponse(saved, userId);
    }
    /** Soft delete: the document stays, but nobody can see it any more. */
    public void delete(String postId, String userId) {
        Post post = ownedPost(postId, userId);
        post.delete();
        postRepository.save(post);
    }
    public PostResponse get(String postId, String viewerId) { return postAssembler.toResponse(visiblePost(postId, viewerId), viewerId); }
    public List<PostResponse> mine(String userId) {
        userService.getActiveUser(userId);
        return postAssembler.toResponses(postRepository.findByUserIdAndStatusNotOrderByUpdatedAtDesc(userId, PostStatus.DELETED), userId);
    }
    /** Published public ideas of one member (profile page). */
    public List<Post> publicPostsOf(String userId) {
        return postRepository.findByUserIdAndStatusAndVisibilityOrderByPublishedAtDesc(userId, PostStatus.ACTIVE, Visibility.PUBLIC);
    }
    /** Published ideas shown on a profile: public ones, plus the member's own private ideas when they look at their own profile. */
    public List<Post> postsOnProfile(String userId, String viewerId) {
        if (userId.equals(viewerId)) return postRepository.findByUserIdAndStatusOrderByPublishedAtDesc(userId, PostStatus.ACTIVE);
        return publicPostsOf(userId);
    }
    /** The ideas with these ids that the viewer may see, in the order of the ids. */
    public List<Post> visiblePosts(List<String> postIds, String viewerId) {
        Map<String, Post> found = new ArrayList<>(postRepository.findAllById(postIds)).stream().collect(Collectors.toMap(Post::getPostId, Function.identity()));
        return postIds.stream().map(found::get).filter(post -> post != null && canView(post, viewerId)).toList();
    }
    public Post visiblePost(String postId, String viewerId) {
        return postRepository.findById(postId).filter(post -> canView(post, viewerId))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Idea not found."));
    }
    /** Owners see their drafts and private ideas; everyone else only sees published public ones. */
    static boolean canView(Post post, String viewerId) {
        if (post.getStatus() == PostStatus.DELETED) return false;
        if (post.getUserId().equals(viewerId)) return true;
        return post.getStatus() == PostStatus.ACTIVE && post.getVisibility() == Visibility.PUBLIC;
    }
    private void validate(PostRequest request) {
        if (request.status() != PostStatus.DRAFT && request.status() != PostStatus.ACTIVE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New ideas can only be saved as DRAFT or ACTIVE.");
        if (request.mediaUrls() != null) request.mediaUrls().forEach(MediaUrls::requireOwnFile);
    }
    private Post ownedPost(String postId, String userId) {
        userService.getActiveUser(userId);
        return postRepository.findByPostIdAndUserId(postId, userId).filter(post -> post.getStatus() != PostStatus.DELETED)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Idea not found or you do not own it."));
    }
    private Post editablePost(String postId, String userId) {
        Post post = ownedPost(postId, userId);
        if (post.getStatus() == PostStatus.HIDDEN) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This idea was hidden by the team and cannot be changed.");
        return post;
    }
}
