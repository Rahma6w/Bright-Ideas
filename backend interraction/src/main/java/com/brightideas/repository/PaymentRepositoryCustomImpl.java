package com.brightideas.repository;

import com.brightideas.entity.Payment;
import com.brightideas.entity.PaymentStatus;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

public class PaymentRepositoryCustomImpl implements PaymentRepositoryCustom {

    private final MongoTemplate mongo;

    public PaymentRepositoryCustomImpl(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Optional<Payment> transitionFromPending(String providerReference, PaymentStatus newStatus) {
        Query pending = Query.query(Criteria.where("providerReference").is(providerReference)
                .and("status").is(PaymentStatus.PENDING));
        Update update = new Update().set("status", newStatus).set("updatedAt", Instant.now());
        Payment updated = mongo.findAndModify(pending, update, FindAndModifyOptions.options().returnNew(true), Payment.class);
        return Optional.ofNullable(updated);
    }
}
