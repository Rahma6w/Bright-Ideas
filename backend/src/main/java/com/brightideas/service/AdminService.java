package com.brightideas.service;

/* Bright Ideas — Service métier (AdminService) implémentant les règles applicatives et validations. */
import com.brightideas.credits.CreditTransaction;
import com.brightideas.credits.CreditTransactionRepository;
import com.brightideas.credits.GiftType;
import com.brightideas.credits.TransactionType;
import com.brightideas.dto.*;
import com.brightideas.entity.*;
import com.brightideas.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Numbers and moderation tools for the staff dashboard. Everything here is for members with the ADMIN role.
 * The data sets of a community project are small, so the figures are computed in memory from the collections.
 */
@Service
/** Définition de class AdminService. */
public class AdminService {
    private static final int REPORT_SLA_HOURS = 24;

    private final UserRepository users;
    private final PostRepository posts;
    private final CommentRepository comments;
    private final BadgeRequestRepository badgeRequests;
    private final ReportRepository reports;
    private final UserService userService;
    private final CreditTransactionRepository giftTransactions;

    public AdminService(UserRepository users, PostRepository posts, CommentRepository comments, BadgeRequestRepository badgeRequests,
                        ReportRepository reports, UserService userService, CreditTransactionRepository giftTransactions) {
        this.users = users; this.posts = posts; this.comments = comments; this.badgeRequests = badgeRequests;
        this.reports = reports; this.userService = userService; this.giftTransactions = giftTransactions;
    }

    /** The signed-in user, who must be an active staff member. */
    public User requireAdmin(String userId) {
        User user = userService.getActiveUser(userId);
        if (user.getRole() != Role.ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only staff members can open the dashboard.");
        return user;
    }

    // ---------- Overview ----------

    /** Méthode overview : exécute cette opération métier. */
    public AdminOverview overview(String rangeId) {
        DashboardRange range = DashboardRange.parse(rangeId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthAgo = now.minusDays(30);

        List<Post> allPosts = posts.findAll().stream().filter(post -> post.getStatus() != PostStatus.DELETED).toList();
        List<Post> published = allPosts.stream().filter(post -> post.getStatus() == PostStatus.ACTIVE).toList();
        List<User> members = users.findAll().stream().filter(user -> user.getStatus() == AccountStatus.ACTIVE && user.getRole() == Role.USER).toList();
        List<Report> allReports = reports.findAll();
        List<BadgeRequest> requests = badgeRequests.findAll();

        int ideasBefore = (int) published.stream().filter(post -> !publishedTime(post).isAfter(monthAgo)).count();
        int membersBefore = (int) members.stream().filter(user -> user.getCreatedAt() != null && !user.getCreatedAt().isAfter(monthAgo)).count();
        int openReports = (int) allReports.stream().filter(report -> report.getStatus() != ReportStatus.RESOLVED).count();
        int overdue = (int) allReports.stream()
            .filter(report -> report.getStatus() == ReportStatus.OPEN && report.getCreatedAt().isBefore(now.minusHours(REPORT_SLA_HOURS))).count();
        int pending = (int) requests.stream().filter(request -> request.getStatus() == BadgeRequestStatus.PENDING).count();
        LocalDate today = now.toLocalDate();
        int actionedToday = (int) requests.stream()
            .filter(request -> request.getStatus() != BadgeRequestStatus.PENDING && request.getReviewedAt() != null && request.getReviewedAt().toLocalDate().equals(today)).count();

        AdminOverview.Kpis kpis = new AdminOverview.Kpis(published.size(), growth(published.size(), ideasBefore), members.size(),
            growth(members.size(), membersBefore), openReports, overdue, pending, actionedToday);
        return new AdminOverview(kpis, velocity(range, now, allPosts), categories(published), giftStats(), java.time.Instant.now());
    }

    /** Gifts by tier, and by the category of the idea that received them (gifts to a member have no category). */
    private AdminOverview.GiftStats giftStats() {
        List<CreditTransaction> gifts = giftTransactions.findAll().stream()
            .filter(transaction -> transaction.getType() == TransactionType.GIFT_POST || transaction.getType() == TransactionType.GIFT_MEMBER).toList();
        long sparksSpent = gifts.stream().mapToLong(transaction -> transaction.getGift().price()).sum();

        List<AdminOverview.GiftTierCount> byTier = Arrays.stream(GiftType.values())
            .map(gift -> new AdminOverview.GiftTierCount(gift.name(), gift.label(), (int) gifts.stream().filter(transaction -> transaction.getGift() == gift).count()))
            .toList();

        Set<String> postIds = gifts.stream().map(CreditTransaction::getPostId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, Category> categoryOfPost = new HashMap<>();
        posts.findAllById(postIds).forEach(post -> categoryOfPost.put(post.getPostId(), post.getCategory()));
        Map<Category, Long> counts = gifts.stream().map(CreditTransaction::getPostId).filter(categoryOfPost::containsKey)
            .collect(Collectors.groupingBy(categoryOfPost::get, Collectors.counting()));
        long forIdeas = counts.values().stream().mapToLong(Long::longValue).sum();
        List<AdminOverview.CategoryCount> byCategory = counts.entrySet().stream()
            .sorted(Map.Entry.<Category, Long>comparingByValue().reversed())
            .map(entry -> new AdminOverview.CategoryCount(entry.getKey(), entry.getValue().intValue(),
                Math.round(entry.getValue() * 1000.0 / forIdeas) / 10.0))
            .toList();
        return new AdminOverview.GiftStats(gifts.size(), sparksSpent, byTier, byCategory);
    }

    /** Méthode growth : exécute cette opération métier. */
    private static Integer growth(int now, int before) {
        return before == 0 ? null : (int) Math.round((now - before) * 100.0 / before);
    }

    /** Méthode publishedTime : exécute cette opération métier. */
    private static LocalDateTime publishedTime(Post post) {
        return post.getPublishedAt() != null ? post.getPublishedAt() : post.getCreatedAt();
    }

    /** Méthode inside : exécute cette opération métier. */
    private static boolean inside(LocalDateTime time, LocalDateTime[] window) {
        return time != null && !time.isBefore(window[0]) && time.isBefore(window[1]);
    }

    private AdminOverview.Velocity velocity(DashboardRange range, LocalDateTime now, List<Post> allPosts) {
        List<String> labels = new ArrayList<>();
        List<LocalDateTime[]> windows = new ArrayList<>();
        switch (range) {
            case D30 -> {
                // Four weeks ending now.
                for (int i = 4; i >= 1; i--) {
                    labels.add("Wk " + (5 - i));
                    LocalDateTime end = i == 1 ? now.plusMinutes(1) : now.minusDays(7L * (i - 1));
                    windows.add(new LocalDateTime[] {now.minusDays(7L * i), end});
                }
            }
            case D90 -> {
                // The current calendar month and the two before it.
                for (int back = 2; back >= 0; back--) {
                    YearMonth month = YearMonth.from(now).minusMonths(back);
                    labels.add(month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
                    windows.add(new LocalDateTime[] {month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay()});
                }
            }
            case YTD -> {
                // The quarters of this year up to the current one.
                int quarters = (now.getMonthValue() - 1) / 3 + 1;
                for (int q = 0; q < quarters; q++) {
                    labels.add("Q" + (q + 1));
                    LocalDateTime start = LocalDate.of(now.getYear(), q * 3 + 1, 1).atStartOfDay();
                    windows.add(new LocalDateTime[] {start, start.plusMonths(3)});
                }
            }
        }
        List<Integer> submitted = new ArrayList<>();
        List<Integer> published = new ArrayList<>();
        for (LocalDateTime[] window : windows) {
            submitted.add((int) allPosts.stream().filter(post -> inside(post.getCreatedAt(), window)).count());
            published.add((int) allPosts.stream().filter(post -> post.getStatus() == PostStatus.ACTIVE && inside(publishedTime(post), window)).count());
        }
        return new AdminOverview.Velocity(range.id(), labels, submitted, published);
    }

    private List<AdminOverview.CategoryCount> categories(List<Post> published) {
        if (published.isEmpty()) return List.of();
        Map<Category, Long> counts = published.stream().collect(Collectors.groupingBy(Post::getCategory, Collectors.counting()));
        return counts.entrySet().stream()
            .sorted(Map.Entry.<Category, Long>comparingByValue().reversed())
            .map(entry -> new AdminOverview.CategoryCount(entry.getKey(), entry.getValue().intValue(),
                Math.round(entry.getValue() * 1000.0 / published.size()) / 10.0))
            .toList();
    }

    // ---------- Badge approval queue ----------

    /** Méthode badgeQueue : exécute cette opération métier. */
    public BadgeQueue badgeQueue() {
        List<BadgeRequest> all = badgeRequests.findAll().stream()
            .sorted(Comparator.comparing(BadgeRequest::getSubmittedAt, Comparator.nullsLast(Comparator.reverseOrder()))).toList();
        int pending = (int) all.stream().filter(request -> request.getStatus() == BadgeRequestStatus.PENDING).count();
        int approved = (int) all.stream().filter(request -> request.getStatus() == BadgeRequestStatus.APPROVED).count();
        return new BadgeQueue(badgeResponses(all), pending, approved, all.size() - pending - approved);
    }

    /** APPROVED gives the member the badge; moving a request away from APPROVED takes it back. */
    public BadgeRequestResponse decideBadge(String requestId, BadgeRequestStatus status, String adminId) {
        BadgeRequest request = badgeRequests.findById(requestId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Badge request not found."));
        if (request.getStatus() != status) {
            boolean wasApproved = request.getStatus() == BadgeRequestStatus.APPROVED;
            if (status == BadgeRequestStatus.PENDING) request.reopen(); else request.decide(status, adminId);
            badgeRequests.save(request);

            User member = users.findById(request.getUserId()).orElse(null);
            if (member != null && status == BadgeRequestStatus.APPROVED) {
                member.addBadge(request.getBadge());
                users.save(member);
            } else if (member != null && wasApproved) {
                boolean grantedByAnother = badgeRequests.findAll().stream().anyMatch(other -> !other.getRequestId().equals(requestId)
                    && other.getUserId().equals(request.getUserId()) && other.getBadge().equals(request.getBadge())
                    && other.getStatus() == BadgeRequestStatus.APPROVED);
                if (!grantedByAnother) {
                    member.removeBadge(request.getBadge());
                    users.save(member);
                }
            }
        }
        return badgeResponses(List.of(request)).get(0);
    }

    /** Méthode badgeResponses : exécute cette opération métier. */
    private List<BadgeRequestResponse> badgeResponses(List<BadgeRequest> requests) {
        Set<String> ids = new HashSet<>();
        requests.forEach(request -> {
            ids.add(request.getUserId());
            if (request.getReviewerId() != null) ids.add(request.getReviewerId());
        });
        Map<String, UserSummary> people = userService.summaries(ids);
        return requests.stream().map(request -> BadgeRequestResponse.from(request, people.get(request.getUserId()),
            request.getReviewerId() == null ? null : people.get(request.getReviewerId()).name())).toList();
    }

    // ---------- Moderation ----------

    /** status: "all", OPEN, IN_REVIEW or RESOLVED. Newest activity first. */
    public ReportPage reports(String status, String search, int page, int size) {
        int pageSize = Math.min(Math.max(size, 1), 50);
        int pageNumber = Math.max(page, 0);
        ReportStatus wanted = parseStatus(status);
        List<Report> matching = reports.findAll().stream().filter(report -> wanted == null || report.getStatus() == wanted).toList();

        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<ReportResponse> responses = reportResponses(matching).stream()
            .filter(response -> query.isEmpty() || String.join(" ", response.itemLabel(), response.targetTitle(), response.reason(),
                response.reporterName(), response.reviewerName() == null ? "" : response.reviewerName()).toLowerCase(Locale.ROOT).contains(query))
            .sorted(Comparator.comparing(ReportResponse::updatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();

        int from = Math.min(pageNumber * pageSize, responses.size());
        int to = Math.min(from + pageSize, responses.size());
        return new ReportPage(responses.subList(from, to), responses.size(), pageNumber, pageSize);
    }

    /** Méthode decideReport : exécute cette opération métier. */
    public ReportResponse decideReport(String reportId, ReportStatus status, String adminId) {
        Report report = reports.findById(reportId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
        report.update(status, adminId);
        reports.save(report);
        return reportResponses(List.of(report)).get(0);
    }

    /** Méthode parseStatus : exécute cette opération métier. */
    private static ReportStatus parseStatus(String value) {
        if (value == null || value.isBlank() || value.equalsIgnoreCase("all")) return null;
        try {
            return ReportStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose all, OPEN, IN_REVIEW or RESOLVED.");
        }
    }

    /** Méthode reportResponses : exécute cette opération métier. */
    private List<ReportResponse> reportResponses(List<Report> list) {
        Set<String> postIds = list.stream().filter(report -> report.getTargetType() == ReportTarget.POST).map(Report::getTargetId).collect(Collectors.toSet());
        Set<String> commentIds = list.stream().filter(report -> report.getTargetType() == ReportTarget.COMMENT).map(Report::getTargetId).collect(Collectors.toSet());
        Map<String, Post> postsById = new HashMap<>();
        posts.findAllById(postIds).forEach(post -> postsById.put(post.getPostId(), post));
        Map<String, User> profilesById = new HashMap<>();
        users.findAllById(list.stream().filter(report -> report.getTargetType() == ReportTarget.PROFILE).map(Report::getTargetId).collect(Collectors.toSet()))
            .forEach(user -> profilesById.put(user.getUserId(), user));
        Map<String, Comment> commentsById = new HashMap<>();
        comments.findAllById(commentIds).forEach(comment -> commentsById.put(comment.getCommentId(), comment));

        Set<String> personIds = new HashSet<>();
        list.forEach(report -> {
            personIds.add(report.getReporterId());
            if (report.getReviewerId() != null) personIds.add(report.getReviewerId());
        });
        Map<String, UserSummary> people = userService.summaries(personIds);

        return list.stream().map(report -> {
            boolean isPost = report.getTargetType() == ReportTarget.POST;
            boolean isProfile = report.getTargetType() == ReportTarget.PROFILE;
            String label = (isPost ? "Idea #" : isProfile ? "Profile #" : "Reply #") + shortId(report.getTargetId());
            String title;
            if (isProfile) {
                User profile = profilesById.get(report.getTargetId());
                title = profile == null ? "(removed)" : profile.getName() + " (@" + profile.getUsername() + ")";
            } else if (isPost) {
                Post post = postsById.get(report.getTargetId());
                title = post == null ? "(removed)" : post.getTitle();
            } else {
                Comment comment = commentsById.get(report.getTargetId());
                title = comment == null ? "(removed)" : excerpt(comment.getBody());
            }
            return ReportResponse.from(report, label, title, people.get(report.getReporterId()).name(),
                report.getReviewerId() == null ? null : people.get(report.getReviewerId()).name());
        }).toList();
    }

    /** Méthode shortId : exécute cette opération métier. */
    private static String shortId(String id) {
        return id.length() <= 6 ? id : id.substring(id.length() - 6);
    }

    /** Méthode excerpt : exécute cette opération métier. */
    private static String excerpt(String text) {
        return text.length() <= 60 ? text : text.substring(0, 57) + "...";
    }
}
