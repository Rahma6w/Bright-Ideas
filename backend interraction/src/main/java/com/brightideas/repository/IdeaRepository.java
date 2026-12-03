package com.brightideas.repository;

import com.brightideas.entity.Idea;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IdeaRepository extends MongoRepository<Idea, String>, IdeaRepositoryCustom {

    long countByAuthorId(String authorId);

    boolean existsByAuthorIdAndEngagementGreaterThanEqual(String authorId, long engagement);
}
