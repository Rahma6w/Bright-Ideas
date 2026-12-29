package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (MongoCreditsLedger) (transactions et catalogue). */
import com.brightideas.entity.User;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/** Atomic updates, like ReactionService does for reputation: two quick clicks can never spend the same Sparks twice. */
@Component
/** Définition de class MongoCreditsLedger. */
public class MongoCreditsLedger implements CreditsLedger {
    private final MongoTemplate mongoTemplate;
    public MongoCreditsLedger(MongoTemplate mongoTemplate) { this.mongoTemplate = mongoTemplate; }

    @Override
    /** Méthode debit : exécute cette opération métier. */
    public boolean debit(String userId, int sparks) {
        // The condition "credits >= sparks" and the subtraction happen in one step.
        Query enough = Query.query(Criteria.where("_id").is(userId).and("credits").gte(sparks));
        return mongoTemplate.updateFirst(enough, new Update().inc("credits", -sparks), User.class).getModifiedCount() == 1;
    }

    @Override
    /** Méthode credit : exécute cette opération métier. */
    public void credit(String userId, int sparks) {
        mongoTemplate.updateFirst(byId(userId), new Update().inc("credits", sparks), User.class);
    }

    @Override
    /** Méthode addReputation : exécute cette opération métier. */
    public void addReputation(String userId, int points) {
        mongoTemplate.updateFirst(byId(userId), new Update().inc("reputation", points), User.class);
    }

    @Override
    /** Méthode balance : exécute cette opération métier. */
    public int balance(String userId) {
        User user = mongoTemplate.findById(userId, User.class);
        return user == null ? 0 : user.getCredits();
    }

    private Query byId(String userId) { return Query.query(Criteria.where("_id").is(userId)); }
}
