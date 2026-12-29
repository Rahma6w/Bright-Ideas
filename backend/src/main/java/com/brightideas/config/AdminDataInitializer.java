package com.brightideas.config;

/* Bright Ideas — Configuration Spring Boot (AdminDataInitializer) (sécurité, web ou initialisation). */
import com.brightideas.dto.PasswordValidator;
import com.brightideas.entity.*;
import com.brightideas.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Staff dashboard support for development:
 *  1. a test staff account (so the dashboard can be opened without building an admin sign-up),
 *  2. sample badge requests and reports, made from the members and ideas already in the database.
 * Runs after the demo data (see DevDataInitializer). Samples are created only while their collection is empty.
 */
@Configuration
/** Définition de class AdminDataInitializer. */
public class AdminDataInitializer {
    private static final Logger log = LoggerFactory.getLogger(AdminDataInitializer.class);
    private static final String[] BADGES = {"Community Builder", "Golden Supporter", "Thoughtful Voice"};
    private static final String[] REASONS = {"Community guideline", "Reported language", "Spam or promotion", "Misleading content", "Off topic"};
    // Eight sample reports: status, and how many hours ago each was reported.
    private static final ReportStatus[] REPORT_STATUS = {ReportStatus.OPEN, ReportStatus.IN_REVIEW, ReportStatus.RESOLVED, ReportStatus.OPEN,
        ReportStatus.OPEN, ReportStatus.RESOLVED, ReportStatus.IN_REVIEW, ReportStatus.OPEN};
    private static final int[] REPORT_HOURS_AGO = {50, 1, 20, 6, 30, 70, 4, 2};

    @Bean @Order(2)
    CommandLineRunner seedAdminData(UserRepository users, PostRepository posts, CommentRepository comments, ReactionRepository reactions,
            BadgeRequestRepository badgeRequests, ReportRepository reports, PasswordEncoder passwordEncoder,
            @Value("${app.dev-admin.enabled:true}") boolean devAdmin, @Value("${app.dev-admin.email:staff.admin@example.test}") String adminEmail,
            @Value("${app.dev-admin.password:StaffAdmin2026}") String adminPassword, @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        return args -> {
            try {
                if (devAdmin) createDevAdmin(users, passwordEncoder, adminEmail.trim().toLowerCase(Locale.ROOT), adminPassword);
                if (!seedEnabled) return;
                User reviewer = users.findAll().stream().filter(user -> user.getRole() == Role.ADMIN).findFirst().orElse(null);
                List<User> members = users.findAll().stream().filter(user -> user.getRole() == Role.USER && user.getStatus() == AccountStatus.ACTIVE).toList();
                if (members.isEmpty()) return;
                if (badgeRequests.count() == 0) seedBadgeRequests(badgeRequests, users, posts, comments, reactions, members, reviewer);
                if (reports.count() == 0) seedReports(reports, posts, comments, members, reviewer);
            } catch (RuntimeException ex) {
                // The dashboard samples are a convenience: never stop the application for them.
                log.warn("Could not prepare the staff dashboard data: {}", ex.getMessage());
            }
        };
    }

    /** Méthode createDevAdmin : exécute cette opération métier. */
    private void createDevAdmin(UserRepository users, PasswordEncoder passwordEncoder, String email, String password) {
        if (!new PasswordValidator().isValid(password, null)) {
            throw new IllegalStateException("DEV_ADMIN_PASSWORD needs at least 8 characters, with a letter and a number.");
        }
        if (users.findByEmail(email).isPresent()) return;
        User admin = new User("Staff Admin", "staff.admin", email, passwordEncoder.encode(password), Role.ADMIN);
        admin.updateProfile("Staff Admin", "Moderates ideas and reviews badge requests.", "", null);
        users.save(admin);
        log.warn("DEV ADMIN account created: {} (password from DEV_ADMIN_PASSWORD). Set DEV_ADMIN=false to turn this off in production.", email);
    }

    private void seedBadgeRequests(BadgeRequestRepository badgeRequests, UserRepository users, PostRepository posts, CommentRepository comments,
            ReactionRepository reactions, List<User> members, User reviewer) {
        List<Post> published = posts.findAll().stream().filter(post -> post.getStatus() == PostStatus.ACTIVE).toList();
        List<Reaction> allReactions = reactions.findAll();
        List<Comment> allComments = comments.findAll();
        List<User> candidates = members.stream().sorted(Comparator.comparingInt(User::getReputation).reversed()).limit(12).toList();

        int created = 0;
        for (User member : candidates) {
            if (created == 6) break;
            String badge = BADGES[created % BADGES.length];
            if (member.getBadges().contains(badge)) continue;

            Set<String> ownIdeas = new HashSet<>();
            published.stream().filter(post -> post.getUserId().equals(member.getUserId())).forEach(post -> ownIdeas.add(post.getPostId()));
            long fires = allReactions.stream().filter(reaction -> reaction.getType() == ReactionType.FIRE && ownIdeas.contains(reaction.getPostId())).count();
            long replies = allComments.stream().filter(comment -> comment.getUserId().equals(member.getUserId())).count();
            String evidence = ownIdeas.size() + " ideas shared · " + fires + " Fire received · " + replies + " replies written";

            BadgeRequest request = new BadgeRequest(member.getUserId(), badge, evidence, LocalDateTime.now().minusDays(created + 1L).minusHours(created * 3L));
            if (reviewer != null && created == 4) {
                request.decide(BadgeRequestStatus.APPROVED, reviewer.getUserId());
                member.addBadge(badge);
                users.save(member);
            } else if (reviewer != null && created == 5) {
                request.decide(BadgeRequestStatus.REJECTED, reviewer.getUserId());
            }
            badgeRequests.save(request);
            created++;
        }
        if (created > 0) log.info("Staff dashboard: {} sample badge requests created.", created);
    }

    /** Méthode seedReports : exécute cette opération métier. */
    private void seedReports(ReportRepository reports, PostRepository posts, CommentRepository comments, List<User> members, User reviewer) {
        List<Post> published = posts.findAll().stream().filter(post -> post.getStatus() == PostStatus.ACTIVE).toList();
        List<Comment> allComments = comments.findAll();
        if (published.isEmpty()) return;

        for (int i = 0; i < REPORT_STATUS.length; i++) {
            boolean aboutReply = i % 3 == 2 && !allComments.isEmpty();
            ReportTarget type = aboutReply ? ReportTarget.COMMENT : ReportTarget.POST;
            String targetId = aboutReply ? allComments.get(i % allComments.size()).getCommentId() : published.get(i % published.size()).getPostId();
            User reporter = members.get(i % members.size());
            LocalDateTime reportedAt = LocalDateTime.now().minusHours(REPORT_HOURS_AGO[i]);
            Report report = new Report(type, targetId, REASONS[i % REASONS.length], reporter.getUserId(), reportedAt);
            if (reviewer != null && REPORT_STATUS[i] != ReportStatus.OPEN) {
                report.reviewedAt(REPORT_STATUS[i], reviewer.getUserId(), reportedAt.plusMinutes(40));
            }
            reports.save(report);
        }
        log.info("Staff dashboard: {} sample reports created.", REPORT_STATUS.length);
    }
}
