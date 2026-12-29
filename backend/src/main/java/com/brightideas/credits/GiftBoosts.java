package com.brightideas.credits;

/* Bright Ideas — Module Crédits Sparks & Cadeaux (GiftBoosts) (transactions et catalogue). */
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** What gifts each idea received: used by the feed ranking (boost) and shown on the idea (counts). */
@Component
/** Définition de class GiftBoosts. */
public class GiftBoosts {
    private final CreditTransactionRepository transactions;
    public GiftBoosts(CreditTransactionRepository transactions) { this.transactions = transactions; }

    /** What one idea received: how many gifts of each kind, and their boost points together. */
    public record Summary(Map<String, Integer> counts, long boost) {
        public static final Summary NONE = new Summary(Map.of(), 0);
    }

    /** postId -> its gifts (ideas without gifts are simply missing). */
    public Map<String, Summary> summaries(Collection<String> postIds) {
        Map<String, Map<String, Integer>> counts = new HashMap<>();
        Map<String, Long> boosts = new HashMap<>();
        if (postIds.isEmpty()) return Map.of();
        for (CreditTransaction t : transactions.findByPostIdIn(postIds)) {
            counts.computeIfAbsent(t.getPostId(), id -> new LinkedHashMap<>()).merge(t.getGift().name(), 1, Integer::sum);
            boosts.merge(t.getPostId(), (long) t.getBoostPoints(), Long::sum);
        }
        Map<String, Summary> result = new HashMap<>();
        counts.forEach((postId, byGift) -> result.put(postId, new Summary(byGift, boosts.get(postId))));
        return result;
    }

    /** postId -> total boost points (ideas without gifts are simply missing). */
    public Map<String, Long> forPosts(Collection<String> postIds) {
        Map<String, Long> totals = new HashMap<>();
        if (postIds.isEmpty()) return totals;
        for (CreditTransaction t : transactions.findByPostIdIn(postIds)) totals.merge(t.getPostId(), (long) t.getBoostPoints(), Long::sum);
        return totals;
    }
}
