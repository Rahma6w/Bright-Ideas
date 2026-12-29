package com.brightideas;

/* Bright Ideas — Tests unitaires/intégration JUnit (FeedRankingTest). */
import com.brightideas.service.FeedRanking;
import com.brightideas.service.FeedRanking.Candidate;
import com.brightideas.service.FeedSort;
import com.brightideas.service.TimeRange;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FeedRankingTest {
    private final LocalDateTime now = LocalDateTime.of(2026, 1, 31, 12, 0);
    private final List<Candidate> ideas = List.of(
        new Candidate("fresh", now.minusHours(1), "A café bench Alex", 5, 0, 0),
        new Candidate("busy", now.minusHours(30), "Repair pass Omar", 10, 2, 10),
        new Candidate("old", now.minusDays(60), "Seed swap Nora", 90, 0, 0));

    private List<String> ids(FeedSort sort, TimeRange range, String search) {
        return FeedRanking.rank(ideas, sort, range, search, now).stream().map(Candidate::postId).toList();
    }

    @Test void sortsByHotNewAndTop() {
        assertEquals(List.of("fresh", "busy", "old"), ids(FeedSort.HOT, TimeRange.ALL, ""));
        assertEquals(List.of("fresh", "busy", "old"), ids(FeedSort.NEW, TimeRange.ALL, ""));
        assertEquals(List.of("old", "busy", "fresh"), ids(FeedSort.TOP, TimeRange.ALL, ""));
    }

    @Test void filtersByRollingTimeRange() {
        assertEquals(List.of("fresh"), ids(FeedSort.NEW, TimeRange.TODAY, ""));
        assertEquals(List.of("fresh", "busy"), ids(FeedSort.NEW, TimeRange.MONTH, ""));
    }

    @Test void searchNeedsEveryWordAndIgnoresAccents() {
        assertEquals(List.of("fresh"), ids(FeedSort.NEW, TimeRange.ALL, "CAFE alex"));
        assertEquals(List.of(), ids(FeedSort.NEW, TimeRange.ALL, "cafe omar"));
    }

    @Test void giftsBoostAnIdeaInTheFeed() {
        List<Candidate> withGift = List.of(
            new Candidate("fresh", now.minusHours(1), "A café bench Alex", 5, 0, 0),
            new Candidate("gifted", now.minusHours(1), "Gifted idea", 0, 0, 0, 20));
        assertEquals(List.of("gifted", "fresh"), FeedRanking.rank(withGift, FeedSort.HOT, TimeRange.ALL, "", now).stream().map(Candidate::postId).toList());
        assertEquals(List.of("gifted", "fresh"), FeedRanking.rank(withGift, FeedSort.TOP, TimeRange.ALL, "", now).stream().map(Candidate::postId).toList());
    }

    @Test void aBoostFadesAsTheIdeaGetsOlder() {
        List<Candidate> oldGift = List.of(
            new Candidate("fresh", now.minusHours(1), "A", 5, 0, 0),
            new Candidate("old-gifted", now.minusDays(30), "B", 0, 0, 0, 20));
        assertEquals(List.of("fresh", "old-gifted"), FeedRanking.rank(oldGift, FeedSort.HOT, TimeRange.ALL, "", now).stream().map(Candidate::postId).toList());
    }
}
