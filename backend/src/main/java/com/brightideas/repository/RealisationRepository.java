package com.brightideas.repository;

import com.brightideas.entity.Realisation;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RealisationRepository extends MongoRepository<Realisation, String> {
    Optional<Realisation> findByPostId(String postId);
    List<Realisation> findByOwnerId(String ownerId);
    List<Realisation> findByConversationIdIn(Collection<String> conversationIds);
}
