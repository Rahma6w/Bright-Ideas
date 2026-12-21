package com.brightideas.dto;

import com.brightideas.entity.Category;
import java.time.Instant;
import java.util.List;

/** Everything the top of the staff dashboard shows. Growth values are null when there is nothing to compare with. */
public record AdminOverview(Kpis kpis, Velocity velocity, List<CategoryCount> categories, Instant generatedAt) {
    public record Kpis(int totalIdeas, Integer ideasGrowthPercent, int activeMembers, Integer membersGrowthPercent,
                       int openReports, int reportsNeedingAttention, int badgeRequestsPending, int badgeActionedToday) { }

    /** One value per label: ideas created ("submitted") and ideas published, in each period. */
    public record Velocity(String range, List<String> labels, List<Integer> submitted, List<Integer> published) { }

    public record CategoryCount(Category category, int count, double sharePercent) { }
}
