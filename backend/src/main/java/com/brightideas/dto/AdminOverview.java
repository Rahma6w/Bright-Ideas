package com.brightideas.dto;

/* Bright Ideas — DTO (AdminOverview) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Category;
import java.time.Instant;
import java.util.List;

/** Everything the top of the staff dashboard shows. Growth values are null when there is nothing to compare with. */
public record AdminOverview(Kpis kpis, Velocity velocity, List<CategoryCount> categories, GiftStats gifts, Instant generatedAt) {
    /** Définition de record Kpis. */
    public record Kpis(int totalIdeas, Integer ideasGrowthPercent, int activeMembers, Integer membersGrowthPercent,
                       int openReports, int reportsNeedingAttention, int badgeRequestsPending, int badgeActionedToday) { }

    /** One value per label: ideas created ("submitted") and ideas published, in each period. */
    public record Velocity(String range, List<String> labels, List<Integer> submitted, List<Integer> published) { }

    /** Gifts sent on the platform: how many, by tier and by the category of the idea that received them. */
    public record GiftStats(int totalGifts, long sparksSpent, List<GiftTierCount> byTier, List<CategoryCount> byCategory) { }

    /** Définition de record GiftTierCount. */
    public record GiftTierCount(String gift, String label, int count) { }

    /** Définition de record CategoryCount. */
    public record CategoryCount(Category category, int count, double sharePercent) { }
}
