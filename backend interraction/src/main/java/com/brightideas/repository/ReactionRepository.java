package com.brightideas.repository;

import com.brightideas.entity.Reaction;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReactionRepository extends MongoRepository<Reaction, String> {

    Optional<Reaction> findByIdeaIdAndUserId(String ideaId, String userId);

    List<Reaction> findByUserIdAndIdeaIdIn(String userId, Collection<String> ideaIds);
}
