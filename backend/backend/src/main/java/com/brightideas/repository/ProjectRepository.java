package com.brightideas.repository;

import com.brightideas.entity.Project;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByUserIdOrderByCreatedAtAsc(String userId);
    Optional<Project> findByProjectIdAndUserId(String projectId, String userId);
}
