package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (CommentRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.Collection;
import java.util.List;

/** Définition de interface CommentRepository. */
public interface CommentRepository extends MongoRepository<Comment, String> {
    List<Comment> findByPostIdOrderByCreatedAtAsc(String postId);
    List<Comment> findByUserIdOrderByCreatedAtDesc(String userId);
    long countByUserId(String userId);
    long countByUserIdAndWarmWelcomeTrue(String userId);

    /** Loads only the post id of each reply, enough to count replies. */
    @Query(value = "{ 'postId': { $in: ?0 } }", fields = "{ 'postId': 1 }")
    List<Comment> findReplyRefsByPostIds(Collection<String> postIds);
}
