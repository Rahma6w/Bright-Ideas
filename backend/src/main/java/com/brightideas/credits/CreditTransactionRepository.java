package com.brightideas.credits;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CreditTransactionRepository extends MongoRepository<CreditTransaction, String> {
    /** History of a member: what they bought, sent, and received. */
    List<CreditTransaction> findTop50ByUserIdOrRecipientIdOrderByCreatedAtDesc(String userId, String recipientId);
    List<CreditTransaction> findByPostIdIn(Collection<String> postIds);
    List<CreditTransaction> findByPostId(String postId);
    /** Gifts a member sent, and gifts a member received (for the gift badges). */
    long countByUserIdAndTypeIn(String userId, Collection<TransactionType> types);
    long countByRecipientIdAndTypeIn(String recipientId, Collection<TransactionType> types);
    /** How many free gifts a member sent since the given moment (the daily limit). */
    long countByUserIdAndGiftAndCreatedAtAfter(String userId, GiftType gift, LocalDateTime since);
}
