package com.brightideas.repository;

import com.brightideas.entity.Badge;
import com.brightideas.entity.User;
import com.mongodb.client.result.UpdateResult;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

public class UserRepositoryCustomImpl implements UserRepositoryCustom {

    private final MongoTemplate mongo;

    public UserRepositoryCustomImpl(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public void addReputation(String userId, long delta) {
        mongo.updateFirst(byId(userId), new Update().inc("reputation", delta), User.class);
    }

    @Override
    public void addCredits(String userId, long amount) {
        mongo.updateFirst(byId(userId), new Update().inc("credits", amount), User.class);
    }

    @Override
    public boolean tryDebitCredits(String userId, long amount) {
        Query enoughCredits = Query.query(Criteria.where("_id").is(userId).and("credits").gte(amount));
        UpdateResult result = mongo.updateFirst(enoughCredits, new Update().inc("credits", -amount), User.class);
        return result.getModifiedCount() == 1;
    }

    @Override
    public void addBadge(String userId, Badge badge) {
        mongo.updateFirst(byId(userId), new Update().addToSet("badges", badge), User.class);
    }

    private static Query byId(String userId) {
        return Query.query(Criteria.where("_id").is(userId));
    }
}
