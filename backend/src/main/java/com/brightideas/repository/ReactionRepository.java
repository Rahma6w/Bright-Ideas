package com.brightideas.repository;

import com.brightideas.entity.Reaction;
import com.brightideas.entity.ReactionType;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Collection;
import java.util.List;

public interface ReactionRepository extends MongoRepository<Reaction, String> {
    List<Reaction> findByPostIdIn(Collection<String> postIds);
    List<Reaction> findByUserIdAndTypeOrderByCreatedAtDesc(String userId, ReactionType type);
}
