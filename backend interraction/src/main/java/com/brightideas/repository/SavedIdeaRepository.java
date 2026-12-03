package com.brightideas.repository;

import com.brightideas.entity.SavedIdea;
import java.util.Collection;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SavedIdeaRepository extends MongoRepository<SavedIdea, String> {

    boolean existsByUserIdAndIdeaId(String userId, String ideaId);

    long deleteByUserIdAndIdeaId(String userId, String ideaId);

    /** Most recently saved first. */
    List<SavedIdea> findByUserIdOrderBySavedAtDesc(String userId);

    List<SavedIdea> findByUserIdAndIdeaIdIn(String userId, Collection<String> ideaIds);
}
