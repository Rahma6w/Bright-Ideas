package com.brightideas.service;

import com.brightideas.dto.*;
import com.brightideas.entity.Reaction;
import com.brightideas.entity.ReactionType;
import com.brightideas.entity.User;
import com.brightideas.repository.ReactionRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProfileService {
    private final UserRepository userRepository;
    private final UserService userService;
    private final PostService postService;
    private final CommentService commentService;
    private final ReactionRepository reactionRepository;
    private final PostAssembler postAssembler;
    public ProfileService(UserRepository userRepository, UserService userService, PostService postService, CommentService commentService,
            ReactionRepository reactionRepository, PostAssembler postAssembler) {
        this.userRepository = userRepository; this.userService = userService; this.postService = postService;
        this.commentService = commentService; this.reactionRepository = reactionRepository; this.postAssembler = postAssembler;
    }

    public UserResponse me(String userId) { return UserResponse.from(userService.getActiveUser(userId)); }

    public UserResponse update(String userId, ProfileRequest request) {
        User user = userService.getActiveUser(userId);
        user.updateProfile(request.name().trim(), trimmed(request.bio()), trimmed(request.location()), MediaUrls.optionalImage(request.avatarUrl()));
        return UserResponse.from(userRepository.save(user));
    }

    public ProfileResponse profile(String userId, String viewerId) {
        User user = userService.getUser(userId);
        return ProfileResponse.from(user, postService.publicPostsOf(userId).size(), commentService.byUser(userId, viewerId).size(), supportedIds(userId, viewerId).size());
    }
    public List<PostResponse> posts(String userId, String viewerId) {
        userService.getUser(userId);
        return postAssembler.toResponses(postService.publicPostsOf(userId), viewerId);
    }
    public List<CommentResponse> comments(String userId, String viewerId) {
        userService.getUser(userId);
        return commentService.byUser(userId, viewerId);
    }
    /** Ideas this member currently gives Fire to. */
    public List<PostResponse> supporting(String userId, String viewerId) {
        userService.getUser(userId);
        return postAssembler.toResponses(postService.visiblePosts(supportedIds(userId, viewerId), viewerId), viewerId);
    }
    private List<String> supportedIds(String userId, String viewerId) {
        List<String> ids = reactionRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, ReactionType.FIRE).stream().map(Reaction::getPostId).toList();
        return postService.visiblePosts(ids, viewerId).stream().map(post -> post.getPostId()).toList();
    }
    private static String trimmed(String value) { return value == null ? "" : value.trim(); }
}
