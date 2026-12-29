package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (PostRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Category;
import com.brightideas.entity.Post;
import com.brightideas.entity.PostStatus;
import com.brightideas.entity.Visibility;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

/** Définition de interface PostRepository. */
public interface PostRepository extends MongoRepository<Post, String> {
    List<Post> findByUserId(String userId);
    List<Post> findByUserIdAndStatusNotOrderByUpdatedAtDesc(String userId, PostStatus status);
    long countByUserIdAndStatusAndVisibility(String userId, PostStatus status, Visibility visibility);
    Optional<Post> findByPostIdAndUserId(String postId, String userId);
    List<Post> findByStatusAndVisibility(PostStatus status, Visibility visibility);
    List<Post> findByStatusAndVisibilityAndCategory(PostStatus status, Visibility visibility, Category category);
    List<Post> findByUserIdAndStatusOrderByPublishedAtDesc(String userId, PostStatus status);
    List<Post> findByUserIdAndStatusAndVisibilityOrderByPublishedAtDesc(String userId, PostStatus status, Visibility visibility);
}
