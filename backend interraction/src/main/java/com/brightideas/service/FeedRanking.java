package com.brightideas.service;

import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/**
 * Feed ranking and search rules. Same rules as the frontend (utils/ranking.js):
 *
 *   engagement = fire + ice + 2 x replies
 *   hot score  = engagement / (age in hours + 2) ^ 1.5
 *
 *   Hot: highest hot score    New: latest first    Top: highest engagement
 *   Ties are broken by publication date, newest first.
 *
 * Pure functions with no Spring or database dependency, so they are easy to unit test.
 */
public final class FeedRanking {

    private static final double HOUR_IN_MS = 3_600_000d;
    private static final long REPLY_WEIGHT = 2;
    private static final double HOT_AGE_OFFSET = 2;
    private static final double HOT_GRAVITY = 1.5;
    private static final int MAX_SEARCH_WORDS = 8;

    private FeedRanking() {
    }

    public static long engagement(long fire, long ice, long replies) {
        return fire + ice + REPLY_WEIGHT * replies;
    }

    public static double ageInHours(Instant createdAt, Instant now) {
        return Math.max(0, Duration.between(createdAt, now).toMillis() / HOUR_IN_MS);
    }

    public static double hotScore(long engagement, Instant createdAt, Instant now) {
        return engagement / Math.pow(ageInHours(createdAt, now) + HOT_AGE_OFFSET, HOT_GRAVITY);
    }

    /** Sorts by hot score (highest first), newest first on ties. Does not modify the input. */
    public static <T> List<T> sortHot(
            Collection<T> items,
            Function<T, Instant> createdAt,
            ToLongFunction<T> engagement,
            Instant now) {
        Comparator<T> byHotScore =
                Comparator.comparingDouble((T item) -> hotScore(engagement.applyAsLong(item), createdAt.apply(item), now));
        Comparator<T> byNewest = Comparator.comparing(createdAt);
        List<T> sorted = new ArrayList<>(items);
        sorted.sort(byHotScore.reversed().thenComparing(byNewest.reversed()));
        return sorted;
    }

    /** Lower-cases and strips accents, so "cafe" also finds "café". */
    public static String normalise(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
    }

    /** Words typed in the search box. Every word must appear in the idea's search text. */
    public static List<String> searchWords(String search) {
        String normalised = normalise(search).trim();
        if (normalised.isEmpty()) {
            return List.of();
        }
        return java.util.Arrays.stream(normalised.split("\\s+")).limit(MAX_SEARCH_WORDS).toList();
    }

    /** Text stored on the idea: title, description, author name and category. */
    public static String buildSearchText(String title, String description, String authorName, String categoryLabel) {
        return normalise(String.join(" ", title, description, authorName, categoryLabel));
    }
}
