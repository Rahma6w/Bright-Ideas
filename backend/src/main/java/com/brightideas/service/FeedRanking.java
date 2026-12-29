package com.brightideas.service;

/* Bright Ideas — Service métier (FeedRanking) implémentant les règles applicatives et validations. */
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Feed ranking and search rules (pure functions).
 *
 *   engagement = fire + ice + 2 x replies + boost   (boost = points from gifts, see the credits package)
 *   hot score  = engagement / (age in hours + 2) ^ 1.5
 *
 * Hot: highest hot score. New: latest publication. Top: highest engagement. Ties: newest first.
 */
public final class FeedRanking {
    private FeedRanking() {}

    /** Définition de record Candidate. */
    public record Candidate(String postId, LocalDateTime publishedAt, String searchText, long fire, long ice, long replies, long boost) {
        /** Without gifts. */
        public Candidate(String postId, LocalDateTime publishedAt, String searchText, long fire, long ice, long replies) {
            this(postId, publishedAt, searchText, fire, ice, replies, 0);
        }
        long engagement() { return fire + ice + 2 * replies + boost; }
    }

    static double hotScore(Candidate c, LocalDateTime now) {
        double ageHours = Math.max(0, Duration.between(c.publishedAt(), now).toMillis() / 3_600_000d);
        return c.engagement() / Math.pow(ageHours + 2, 1.5);
    }

    /** Méthode rank : exécute cette opération métier. */
    public static List<Candidate> rank(List<Candidate> candidates, FeedSort sort, TimeRange timeRange, String search, LocalDateTime now) {
        List<String> words = Arrays.stream(normalize(search == null ? "" : search).split("\\s+")).filter(word -> !word.isEmpty()).toList();
        Comparator<Candidate> newest = Comparator.comparing(Candidate::publishedAt).reversed();
        Comparator<Candidate> order = switch (sort) {
            case HOT -> Comparator.<Candidate>comparingDouble(c -> hotScore(c, now)).reversed().thenComparing(newest);
            case NEW -> newest;
            case TOP -> Comparator.comparingLong(Candidate::engagement).reversed().thenComparing(newest);
        };
        return candidates.stream()
            .filter(c -> timeRange.hours() == null || !c.publishedAt().isBefore(now.minusHours(timeRange.hours())))
            .filter(c -> { String text = normalize(c.searchText()); return words.stream().allMatch(text::contains); })
            .sorted(order)
            .toList();
    }

    /** Lower case without accents, so "cafe" also finds "café". */
    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
