package com.brightideas.config;

import com.brightideas.entity.Category;
import com.brightideas.entity.Comment;
import com.brightideas.entity.Idea;
import com.brightideas.entity.Media;
import com.brightideas.entity.MediaType;
import com.brightideas.entity.User;
import com.brightideas.repository.CommentRepository;
import com.brightideas.repository.IdeaRepository;
import com.brightideas.repository.UserRepository;
import com.brightideas.service.FeedRanking;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Loads the same demo content as the frontend's mock data (users, ideas, a few replies), so the React app
 * looks the same once it talks to the API. Runs only when app.seed.enabled=true AND the database has no users.
 *
 * Every demo account uses the password "password123". Never enable this in production.
 * Ids are slugs ("maya-chen") so the avatar paths used by the frontend (/assets/avatars/{id}.svg) keep working.
 * Reaction counts are written directly on the ideas, without individual Reaction documents.
 */
@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);
    private static final String DEMO_PASSWORD = "password123";

    private final UserRepository userRepository;
    private final IdeaRepository ideaRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(
            UserRepository userRepository,
            IdeaRepository ideaRepository,
            CommentRepository commentRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ideaRepository = ideaRepository;
        this.commentRepository = commentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        String passwordHash = passwordEncoder.encode(DEMO_PASSWORD);
        List<User> users = List.of(
                user("alex-morgan", "Alex Morgan", 1720, "Designs public spaces that invite people to stay a while.", "jpg", passwordHash),
                user("maya-chen", "Maya Chen", 2840, "Teacher and community organiser. Believes every street has a library in it.", "svg", passwordHash),
                user("sam-rivera", "Sam Rivera", 2210, "Illustrator turning blank walls into shared canvases.", "svg", passwordHash),
                user("jordan-lee", "Jordan Lee", 1950, "Musician building instruments for absolute beginners.", "svg", passwordHash),
                user("priya-nair", "Priya Nair", 1480, "Citizen-science enthusiast with too many sensors.", "svg", passwordHash),
                user("omar-haddad", "Omar Haddad", 1315, "Helps small shops try new ways of working together.", "svg", passwordHash),
                user("lina-costa", "Lina Costa", 1190, "Nurse interested in health information everyone can understand.", "svg", passwordHash),
                user("theo-martin", "Theo Martin", 860, "Weekend coach for whoever shows up.", "svg", passwordHash),
                user("nora-feld", "Nora Feld", 640, "Fixes things and lends tools.", "svg", passwordHash),
                user("jamie-park", "Jamie Park", 420, "New to the workshop and full of questions.", "svg", passwordHash));
        users.get(users.size() - 1).setCredits(1240); // the signed-in user of the frontend mock
        userRepository.saveAll(users);

        ideaRepository.saveAll(ideas(users));
        commentRepository.saveAll(comments());
        log.info("Seeded demo data. Sign in with jamie-park@example.com / {}", DEMO_PASSWORD);
    }

    private User user(String id, String name, long reputation, String bio, String avatarExtension, String passwordHash) {
        User user = new User();
        user.setId(id);
        user.setEmail(id + "@example.com");
        user.setPasswordHash(passwordHash);
        user.setName(name);
        user.setAvatar("/assets/avatars/" + id + "." + avatarExtension);
        user.setBio(bio);
        user.setReputation(reputation);
        user.setCredits(200);
        return user;
    }

    private List<Idea> ideas(List<User> users) {
        Media parkBench = new Media(MediaType.IMAGE, "/assets/images/park-bench.jpg",
                null, "A curved wooden bench with a built-in speaker in a community garden");
        Media streetGallery = new Media(MediaType.IMAGE, "/assets/images/street-gallery.svg",
                null, "Illustration of five colourful panels along a pavement");
        Media orchestra = new Media(MediaType.VIDEO, "/assets/videos/pocket-orchestra.mp4",
                "/assets/videos/pocket-orchestra-poster.jpg", "Animated sound bars illustrating many instruments playing together");
        Media pickupGames = new Media(MediaType.IMAGE, "/assets/images/pickup-games.svg",
                null, "Illustration of players spread across a sports pitch");

        List<Idea> ideas = new ArrayList<>();
        // id, author, category, age (hours), fire, ice, replies, title, description, media
        ideas.add(idea(users, "park-bench", "alex-morgan", Category.TECH, 2, 128, 18, 24,
                "A park bench that brings people together.",
                "What if public seating could become a place to share local stories, swap playlists, and meet your neighbours?", parkBench));
        ideas.add(idea(users, "skill-library", "maya-chen", Category.EDUCATION, 4, 74, 9, 15,
                "A library where you borrow skills, not just books.",
                "Neighbours list one thing they can teach in an hour. You book a slot, learn it, and offer something back when you are ready.", null));
        ideas.add(idea(users, "street-gallery", "sam-rivera", Category.ART, 7, 52, 6, 11,
                "Turn construction walls into rotating street galleries.",
                "Temporary hoardings stay blank for months. Local artists could claim a panel and show new work until the building opens.", streetGallery));
        ideas.add(idea(users, "pocket-orchestra", "jordan-lee", Category.MUSIC, 11, 41, 12, 8,
                "A pocket orchestra for people who have never played.",
                "Each phone becomes one part of a simple piece. A room of strangers can play something together in ten minutes.", orchestra));
        ideas.add(idea(users, "air-sensors", "priya-nair", Category.SCIENCE, 20, 63, 7, 13,
                "Backyard air sensors that tell a neighbourhood story.",
                "Low-cost sensors on balconies could show which streets are cleanest to walk and when to open the windows.", null));
        ideas.add(idea(users, "repair-pass", "omar-haddad", Category.BUSINESS, 30, 88, 31, 19,
                "One repair pass for every small shop on the street.",
                "A shared monthly pass covering the cobbler, the tailor and the bike mechanic, so fixing beats replacing.", null));
        ideas.add(idea(users, "readable-labels", "lina-costa", Category.MEDICINE, 48, 156, 14, 37,
                "Medication labels you can actually read.",
                "Large type, plain language and a simple day-and-night symbol, designed together with patients and pharmacists.", null));
        ideas.add(idea(users, "pickup-games", "theo-martin", Category.SPORT, 70, 97, 22, 21,
                "Pickup games that welcome first-timers.",
                "A weekly slot where teams are mixed on arrival and one volunteer explains the rules without any pressure.", pickupGames));
        ideas.add(idea(users, "tool-shelf", "nora-feld", Category.OTHER, 96, 33, 5, 0,
                "A neighbourhood tool shelf in every stairwell.",
                "One locked shelf with a drill, a ladder and a sewing kit, plus a paper sign-out sheet.", null));
        ideas.add(idea(users, "walking-maps", "maya-chen", Category.TECH, 130, 210, 40, 52,
                "Offline walking maps made by the people who walk them.",
                "Mark shaded routes, quiet corners and broken kerbs, then share them without needing a data connection.", null));
        ideas.add(idea(users, "market-maths", "sam-rivera", Category.EDUCATION, 240, 301, 25, 64,
                "Teach budgeting with a real classroom market.",
                "Students run stalls for a term, set prices and decide together what to do with the profits.", null));
        ideas.add(idea(users, "window-theatre", "alex-morgan", Category.ART, 360, 120, 11, 18,
                "Window theatre for winter evenings.",
                "Residents stage short shadow plays in lit windows along one street, announced on a hand-drawn map.", null));
        ideas.add(idea(users, "rain-choir", "priya-nair", Category.MUSIC, 528, 87, 8, 12,
                "Gutters that play music when it rains.",
                "Tuned metal drainpipes could turn a grey afternoon into something people stop to hear.", null));
        ideas.add(idea(users, "soil-club", "jordan-lee", Category.SCIENCE, 650, 175, 19, 29,
                "A school soil club that compares notes across cities.",
                "Classes test the ground nearby and swap results with a partner school to see what changes and why.", null));
        ideas.add(idea(users, "quiet-hour-run", "omar-haddad", Category.SPORT, 1080, 402, 51, 88,
                "A quiet-hour running route with working lights.",
                "Map the best lit loop in each district and report dark spots so runners feel safe after work.", null));
        ideas.add(idea(users, "shared-counter", "lina-costa", Category.BUSINESS, 2160, 266, 33, 47,
                "Share one shop counter between three makers.",
                "Rotating days let new businesses test a storefront without carrying the rent alone.", null));
        ideas.add(idea(users, "waiting-room", "theo-martin", Category.MEDICINE, 4800, 143, 17, 26,
                "Waiting rooms that tell you how long you will wait.",
                "A clear, honest queue estimate on a screen or by text, so people can step outside without losing their place.", null));
        ideas.add(idea(users, "seed-post", "nora-feld", Category.OTHER, 9600, 92, 4, 9,
                "A seed swap that travels by post.",
                "Send one envelope of seeds, receive another, and share a photo when something grows.", null));
        return ideas;
    }

    private Idea idea(List<User> users, String id, String authorId, Category category, long ageHours,
                      long fire, long ice, long replies, String title, String description, Media media) {
        String authorName = users.stream().filter(user -> user.getId().equals(authorId)).findFirst().orElseThrow().getName();
        Idea idea = new Idea();
        idea.setId(id);
        idea.setAuthorId(authorId);
        idea.setAuthorName(authorName);
        idea.setCategory(category);
        idea.setCreatedAt(Instant.now().minus(Duration.ofHours(ageHours)));
        idea.setTitle(title);
        idea.setDescription(description);
        idea.setMedia(media);
        idea.setFireCount(fire);
        idea.setIceCount(ice);
        idea.setReplyCount(replies);
        idea.setEngagement(FeedRanking.engagement(fire, ice, replies));
        idea.setSearchText(FeedRanking.buildSearchText(title, description, authorName, category.label()));
        return idea;
    }

    /** A sample of the latest replies; the idea's replyCount keeps the full total, like a paginated API. */
    private List<Comment> comments() {
        List<Comment> comments = new ArrayList<>();
        comments.add(comment("park-bench-reply-1", "park-bench", "maya-chen", 95,
                "I love the story-sharing part. Could older neighbours record memories of the street?"));
        comments.add(comment("park-bench-reply-2", "park-bench", "sam-rivera", 70,
                "The shape could change from park to park. Local artists might design each shell."));
        comments.add(comment("park-bench-reply-3", "park-bench", "jordan-lee", 42,
                "Shared playlists are great, as long as there is a volume limit after dark."));
        comments.add(comment("park-bench-reply-4", "park-bench", "priya-nair", 12,
                "A small solar panel on top could keep it running without new cabling."));
        comments.add(comment("skill-library-reply-1", "skill-library", "theo-martin", 180,
                "I could teach how to warm up properly before a run."));
        comments.add(comment("skill-library-reply-2", "skill-library", "nora-feld", 90,
                "How would you handle someone who cancels at the last minute?"));
        comments.add(comment("skill-library-reply-3", "skill-library", "lina-costa", 25,
                "Please include first-aid basics. One hour goes a long way."));
        return comments;
    }

    private Comment comment(String id, String ideaId, String authorId, long ageMinutes, String body) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setIdeaId(ideaId);
        comment.setAuthorId(authorId);
        comment.setBody(body);
        comment.setCreatedAt(Instant.now().minus(Duration.ofMinutes(ageMinutes)));
        return comment;
    }
}
