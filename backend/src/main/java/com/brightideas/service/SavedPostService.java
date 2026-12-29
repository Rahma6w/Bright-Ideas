package com.brightideas.service;

/* Bright Ideas — Service métier (SavedPostService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.PostResponse;
import com.brightideas.entity.SavedPost;
import com.brightideas.repository.SavedPostRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
/** Définition de class SavedPostService. */
public class SavedPostService {
    private final SavedPostRepository savedPostRepository;
    private final PostService postService;
    private final UserService userService;
    private final PostAssembler postAssembler;
    public SavedPostService(SavedPostRepository savedPostRepository, PostService postService, UserService userService, PostAssembler postAssembler) {
        this.savedPostRepository = savedPostRepository; this.postService = postService; this.userService = userService; this.postAssembler = postAssembler;
    }

    /** Méthode save : exécute cette opération métier. */
    public void save(String postId, String userId) {
        userService.getActiveUser(userId);
        postService.visiblePost(postId, userId);
        // Saving twice keeps the original date.
        if (!savedPostRepository.existsById(SavedPost.idOf(userId, postId))) savedPostRepository.save(new SavedPost(userId, postId));
    }
    /** Méthode unsave : exécute cette opération métier. */
    public void unsave(String postId, String userId) {
        userService.getActiveUser(userId);
        savedPostRepository.deleteById(SavedPost.idOf(userId, postId));
    }
    /** Most recently saved first. */
    public List<PostResponse> list(String userId) {
        userService.getActiveUser(userId);
        List<String> postIds = savedPostRepository.findByUserIdOrderBySavedAtDesc(userId).stream().map(SavedPost::getPostId).toList();
        return postAssembler.toResponses(postService.visiblePosts(postIds, userId), userId);
    }
}
