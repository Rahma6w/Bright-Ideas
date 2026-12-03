package com.brightideas.repository;

import com.brightideas.entity.CreditTransaction;
import com.brightideas.entity.TransactionType;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CreditTransactionRepository extends MongoRepository<CreditTransaction, String> {

    List<CreditTransaction> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    boolean existsByUserIdAndType(String userId, TransactionType type);
}
