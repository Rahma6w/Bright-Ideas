package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (ConversationRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

/** Définition de interface ConversationRepository. */
public interface ConversationRepository extends MongoRepository<Conversation, String> {
    Optional<Conversation> findByPairKey(String pairKey);
    List<Conversation> findByParticipantIdsOrderByLastMessageAtDesc(String userId);
}
