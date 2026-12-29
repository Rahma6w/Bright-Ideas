package com.brightideas.config;

/* Bright Ideas — Configuration Spring Boot (DevDataInitializer) (sécurité, web ou initialisation). */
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

/** Demo content for local development. It only runs when the database has no users. */
@Configuration
/** Définition de class DevDataInitializer. */
public class DevDataInitializer {
    private static final Logger log = LoggerFactory.getLogger(DevDataInitializer.class);

    private static final String PARK = "/assets/images/park-bench.jpg";

    /** username, name, reputation, avatar extension, bio */
    private static final String[][] MEMBERS = {
        {"alexmakes", "Alex Morgan", "1720", "alex-morgan.jpg", "Product designer, neighbourhood optimist, and chronic \"what if?\" asker. Building things that bring us a little closer."},
        {"mayachen", "Maya Chen", "2840", "maya-chen.svg", "Teacher and community organiser. Believes every street has a library in it."},
        {"samrivera", "Sam Rivera", "2210", "sam-rivera.svg", "Illustrator turning blank walls into shared canvases."},
        {"jordanlee", "Jordan Lee", "1950", "jordan-lee.svg", "Musician building instruments for absolute beginners."},
        {"priyanair", "Priya Nair", "1480", "priya-nair.svg", "Citizen-science enthusiast with too many sensors."},
        {"omarhaddad", "Omar Haddad", "1315", "omar-haddad.svg", "Helps small shops try new ways of working together."},
        {"linacosta", "Lina Costa", "1190", "lina-costa.svg", "Nurse interested in health information everyone can understand."},
        {"theomartin", "Theo Martin", "860", "theo-martin.svg", "Weekend coach for whoever shows up."},
        {"norafeld", "Nora Feld", "640", "nora-feld.svg", "Fixes things and lends tools."},
        {"jamiepark", "Jamie Park", "420", "jamie-park.svg", "New to the workshop and full of questions."},
    };

    /** Définition de record Idea. */
    private record Idea(String key, int author, Category category, int ageHours, int fires, int ices, String media, String title, String description) { }

    private static final List<Idea> IDEAS = List.of(
        new Idea("park-bench", 0, Category.TECH, 2, 8, 1, PARK, "A park bench that brings people together.", "What if public seating could become a place to share local stories, swap playlists, and meet your neighbours?"),
        new Idea("skill-library", 1, Category.EDUCATION, 4, 5, 0, null, "A library where you borrow skills, not just books.", "Neighbours list one thing they can teach in an hour. You book a slot, learn it, and offer something back when you are ready."),
        new Idea("street-gallery", 2, Category.ART_CULTURE, 7, 4, 0, "/assets/images/street-gallery.svg", "Turn construction walls into rotating street galleries.", "Temporary hoardings stay blank for months. Local artists could claim a panel and show new work until the building opens."),
        new Idea("pocket-orchestra", 3, Category.ART_CULTURE, 11, 3, 1, "/assets/videos/pocket-orchestra.mp4", "A pocket orchestra for people who have never played.", "Each phone becomes one part of a simple piece. A room of strangers can play something together in ten minutes."),
        new Idea("air-sensors", 4, Category.ENVIRONMENT, 20, 4, 0, null, "Backyard air sensors that tell a neighbourhood story.", "Low-cost sensors on balconies could show which streets are cleanest to walk and when to open the windows."),
        new Idea("third-place", 0, Category.COMMUNITY, 24, 3, 0, null, "Designing for the third place: lessons from local spaces.", "Cafés, libraries and corner benches show what makes people stay. Here is what we can borrow from them."),
        new Idea("repair-pass", 5, Category.BUSINESS, 30, 5, 1, null, "One repair pass for every small shop on the street.", "A shared monthly pass covering the cobbler, the tailor and the bike mechanic, so fixing beats replacing."),
        new Idea("readable-labels", 6, Category.HEALTH, 48, 6, 0, null, "Medication labels you can actually read.", "Large type, plain language and a simple day-and-night symbol, designed together with patients and pharmacists."),
        new Idea("pickup-games", 7, Category.COMMUNITY, 70, 4, 1, "/assets/images/pickup-games.svg", "Pickup games that welcome first-timers.", "A weekly slot where teams are mixed on arrival and one volunteer explains the rules without any pressure."),
        new Idea("soundscapes", 0, Category.HEALTH, 72, 2, 0, null, "How community soundscapes can shape urban wellbeing.", "A short study of the sounds that make a street feel calm, and how neighbours could protect them."),
        new Idea("tool-shelf", 8, Category.OTHER, 96, 2, 0, null, "A neighbourhood tool shelf in every stairwell.", "One locked shelf with a drill, a ladder and a sewing kit, plus a paper sign-out sheet."),
        new Idea("walking-maps", 1, Category.TECH, 130, 7, 1, null, "Offline walking maps made by the people who walk them.", "Mark shaded routes, quiet corners and broken kerbs, then share them without needing a data connection."),
        new Idea("market-maths", 2, Category.EDUCATION, 240, 8, 1, null, "Teach budgeting with a real classroom market.", "Students run stalls for a term, set prices and decide together what to do with the profits."),
        new Idea("window-theatre", 0, Category.ART_CULTURE, 360, 5, 0, null, "Window theatre for winter evenings.", "Residents stage short shadow plays in lit windows along one street, announced on a hand-drawn map."),
        new Idea("quiet-hour-run", 5, Category.COMMUNITY, 1080, 8, 1, null, "A quiet-hour running route with working lights.", "Map the best lit loop in each district and report dark spots so runners feel safe after work."),
        new Idea("seed-post", 8, Category.ENVIRONMENT, 2160, 3, 0, null, "A seed swap that travels by post.", "Send one envelope of seeds, receive another, and share a photo when something grows."));

    /** idea key, member index, age in minutes, text */
    private static final Object[][] REPLIES = {
        {"park-bench", 1, 95, "I love the story-sharing part. Could older neighbours record memories of the street?"},
        {"park-bench", 2, 70, "The shape could change from park to park. Local artists might design each shell."},
        {"park-bench", 3, 42, "Shared playlists are great, as long as there is a volume limit after dark."},
        {"park-bench", 4, 12, "A small solar panel on top could keep it running without new cabling."},
        {"skill-library", 7, 180, "I could teach how to warm up properly before a run."},
        {"skill-library", 8, 90, "How would you handle someone who cancels at the last minute?"},
        {"skill-library", 6, 25, "Please include first-aid basics. One hour goes a long way."},
        {"street-gallery", 0, 300, "Builders might welcome this if the panels are easy to remove."},
        {"street-gallery", 1, 110, "Could one panel be reserved for school projects?"},
        {"pocket-orchestra", 4, 400, "Latency will be the tricky part. Try a shared click track first."},
        {"air-sensors", 5, 600, "Shop owners may host sensors if they can see the results."},
        {"repair-pass", 8, 900, "Count me in. A fair split between shops needs thought."},
        {"readable-labels", 1, 1500, "Translations matter here too."},
    };

    @Bean @Order(1) CommandLineRunner seedDemoData(UserRepository users, PostRepository posts, CommentRepository comments,
            ReactionRepository reactions, ProjectRepository projects, PasswordEncoder passwordEncoder,
            @Value("${app.seed.enabled:true}") boolean enabled, @Value("${app.seed.demo-password:}") String demoPassword) {
        return args -> {
            if (!enabled || users.count() > 0) return;
            boolean canSignIn = !demoPassword.isBlank();
            if (canSignIn && !new PasswordValidator().isValid(demoPassword, null)) {
                throw new IllegalStateException("DEMO_PASSWORD needs at least 8 characters, with a letter and a number.");
            }
            // Without a demo password the accounts get a random one that nobody knows.
            String passwordHash = passwordEncoder.encode(canSignIn ? demoPassword : UUID.randomUUID().toString());

            List<User> members = new ArrayList<>();
            for (int i = 0; i < MEMBERS.length; i++) {
                String[] m = MEMBERS[i];
                // Mariem's reference account keeps its e-mail: alex@example.test
                String email = m[1].split(" ")[0].toLowerCase(Locale.ROOT) + "@example.test";
                User user = new User(m[1], m[0], email, passwordHash, Role.USER);
                user.updateProfile(m[1], m[4], i == 0 ? "London, UK" : "", "/assets/avatars/" + m[3]);
                user.grantDemoStanding(List.of(), i == 0 || i == 9 ? 1240 : 300,
                    Integer.parseInt(m[2]), LocalDateTime.of(2025, 3, 1, 12, 0));
                members.add(users.save(user));
            }

            Map<String, Post> byKey = new HashMap<>();
            for (Idea idea : IDEAS) {
                String authorId = members.get(idea.author()).getUserId();
                Post post = new Post(idea.title(), idea.description(), idea.category(), Visibility.PUBLIC, PostStatus.ACTIVE,
                    idea.media() == null ? List.of() : List.of(idea.media()), true, authorId);
                post.backdate(LocalDateTime.now().minusHours(idea.ageHours()));
                post = posts.save(post);
                byKey.put(idea.key(), post);

                int fires = idea.fires();
                int ices = idea.ices();
                for (User member : members) {
                    if (member.getUserId().equals(authorId) || fires + ices == 0) continue;
                    ReactionType type = fires > 0 ? ReactionType.FIRE : ReactionType.ICE;
                    if (type == ReactionType.FIRE) fires--; else ices--;
                    reactions.save(new Reaction(post.getPostId(), member.getUserId(), type));
                }
            }

            for (Object[] reply : REPLIES) {
                Comment comment = new Comment(byKey.get((String) reply[0]).getPostId(), members.get((Integer) reply[1]).getUserId(), (String) reply[3]);
                comment.backdate(LocalDateTime.now().minusMinutes((Integer) reply[2]));
                comments.save(comment);
            }

            String alex = members.get(0).getUserId();
            projects.save(new Project("The listening bench", "Prototype study", ProjectType.PROTOTYPE, PARK, null, null, alex));
            projects.save(new Project("Small places. Shared stories.", "Community design toolkit", ProjectType.FIELD_NOTES, null, "FIELD NOTES / 001", "PDF · 12 pages · 2.4 MB", alex));

            log.info("Demo data created: {} members, {} ideas. {}", members.size(), IDEAS.size(),
                canSignIn ? "Sign in with alex@example.test or jamie@example.test and your DEMO_PASSWORD."
                          : "Set DEMO_PASSWORD (and empty the database) if you want to sign in to the demo accounts.");
        };
    }
}
