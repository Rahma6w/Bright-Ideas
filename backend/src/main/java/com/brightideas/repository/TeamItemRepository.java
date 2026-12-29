package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (TeamItemRepository) gérant l'accès aux documents. */
import com.brightideas.entity.TeamItem;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/** Définition de interface TeamItemRepository. */
public interface TeamItemRepository extends MongoRepository<TeamItem, String> {
    List<TeamItem> findByPostIdOrderByCreatedAtAsc(String postId);
    long countByPostId(String postId);
    void deleteByPostId(String postId);
}
