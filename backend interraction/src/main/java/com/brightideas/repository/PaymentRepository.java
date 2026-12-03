package com.brightideas.repository;

import com.brightideas.entity.Payment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PaymentRepository extends MongoRepository<Payment, String>, PaymentRepositoryCustom {

    Optional<Payment> findByProviderReference(String providerReference);

    List<Payment> findByUserIdOrderByCreatedAtDesc(String userId);
}
