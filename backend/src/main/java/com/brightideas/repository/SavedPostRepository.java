package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (SavedPostRepository) gérant l'accès aux documents. */
import com.brightideas.entity.SavedPost;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/** Définition de interface SavedPostRepository. */
public interface SavedPostRepository extends MongoRepository<SavedPost, String> {
    List<SavedPost> findByUserIdOrderBySavedAtDesc(String userId);
}
