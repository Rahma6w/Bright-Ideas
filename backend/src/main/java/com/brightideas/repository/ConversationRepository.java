package com.brightideas.repository;

import com.brightideas.entity.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends MongoRepository<Conversation, String> {
    Optional<Conversation> findByPairKey(String pairKey);
    List<Conversation> findByParticipantIdsOrderByLastMessageAtDesc(String userId);
}
