package com.brightideas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class FeedRankingTest {

    private record Item(String id, Instant createdAt, long engagement) {}

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    @Test
    void repliesCountDouble() {
        assertEquals(10 + 2 + 2 * 3, FeedRanking.engagement(10, 2, 3));
    }

    @Test
    void hotScoreMatchesTheFrontendFormula() {
        Instant created = NOW.minus(Duration.ofHours(2));
        // 100 / (2 + 2)^1.5 = 12.5
        assertEquals(12.5, FeedRanking.hotScore(100, created, NOW), 1e-9);
    }

    @Test
    void ideasFromTheFutureAreTreatedAsBrandNew() {
        assertEquals(0, FeedRanking.ageInHours(NOW.plusSeconds(60), NOW), 0);
    }

    @Test
    void hotRankingFavoursRecentEngagementAndBreaksTiesByDate() {
        Item old = new Item("old", NOW.minus(Duration.ofHours(200)), 500);
        Item fresh = new Item("fresh", NOW.minus(Duration.ofHours(3)), 60);
        Item tieA = new Item("tieA", NOW.minus(Duration.ofHours(5)), 0);
        Item tieB = new Item("tieB", NOW.minus(Duration.ofHours(1)), 0);

        List<String> order = FeedRanking.sortHot(List.of(old, tieA, fresh, tieB), Item::createdAt, Item::engagement, NOW)
                .stream().map(Item::id).toList();

        assertEquals(List.of("fresh", "old", "tieB", "tieA"), order);
    }

    @Test
    void searchIgnoresCaseAndAccents() {
        assertEquals("cafe de la gare", FeedRanking.normalise("Café de la GARE"));
        assertEquals(List.of("cafe", "gare"), FeedRanking.searchWords("  Café   gare "));
        assertTrue(FeedRanking.searchWords("   ").isEmpty());
        assertTrue(FeedRanking.searchWords(null).isEmpty());
    }

    @Test
    void searchTextContainsTitleDescriptionAuthorAndCategory() {
        String text = FeedRanking.buildSearchText("A Bench", "Share stories", "Alex Morgan", "Tech");
        assertTrue(text.contains("bench") && text.contains("stories") && text.contains("alex morgan") && text.contains("tech"));
    }
}
