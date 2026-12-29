package com.brightideas.repository;

/* Bright Ideas — Dépôt Spring Data MongoDB (MessageRepository) gérant l'accès aux documents. */
import com.brightideas.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.LocalDateTime;
import java.util.List;

/** Définition de interface MessageRepository. */
public interface MessageRepository extends MongoRepository<Message, String> {
    /** Newest first; the service reverses the page so it reads oldest first. */
    List<Message> findByConversationIdOrderByCreatedAtDescMessageIdDesc(String conversationId, Pageable page);
    List<Message> findByConversationIdAndCreatedAtLessThanOrderByCreatedAtDescMessageIdDesc(String conversationId, LocalDateTime before, Pageable page);
    /** Inclusive on purpose: the client drops the messages it already has, so none can be missed. */
    List<Message> findByConversationIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscMessageIdAsc(String conversationId, LocalDateTime since);
}
