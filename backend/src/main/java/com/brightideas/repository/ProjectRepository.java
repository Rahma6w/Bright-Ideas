package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (ProjectRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Project;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

/** Définition de interface ProjectRepository. */
public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByUserIdOrderByCreatedAtAsc(String userId);
    Optional<Project> findByProjectIdAndUserId(String projectId, String userId);
}
