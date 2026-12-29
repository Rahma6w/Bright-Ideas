package com.brightideas.service;

/* Bright Ideas — Service métier (AdminManagementService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.AdminPage;
import com.brightideas.dto.AdminPostRow;
import com.brightideas.dto.AdminUserRow;
import com.brightideas.entity.*;
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Staff tools ported from Elaa's administration module: search members, suspend or reactivate them,
 * search ideas, hide or restore them. The caller is checked in the controller with AdminService.requireAdmin.
 */
@Service
/** Définition de class AdminManagementService. */
public class AdminManagementService {
    static final int MAX_PAGE_SIZE = 50;
    private final UserRepository users; private final PostRepository posts; private final MongoTemplate mongo; private final AdminActionLog history;

    @org.springframework.beans.factory.annotation.Autowired(required = false) private NotificationService notifications;
    public AdminManagementService(UserRepository users, PostRepository posts, MongoTemplate mongo, AdminActionLog history) {
        this.users = users; this.posts = posts; this.mongo = mongo; this.history = history;
    }

    // ---- members ----

    /** Méthode searchUsers : exécute cette opération métier. */
    public AdminPage<AdminUserRow> searchUsers(String text, AccountStatus status, Role role, int page, int size) {
        int safePage = Math.max(page, 0), safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        List<Criteria> all = new ArrayList<>();
        all.add(Criteria.where("status").ne(AccountStatus.DELETED)); // erased accounts are not listed
        if (text != null && !text.isBlank()) {
            Pattern contains = Pattern.compile(Pattern.quote(text.trim().length() > 60 ? text.trim().substring(0, 60) : text.trim()), Pattern.CASE_INSENSITIVE);
            all.add(new Criteria().orOperator(Criteria.where("name").regex(contains), Criteria.where("username").regex(contains), Criteria.where("email").regex(contains)));
        }
        if (status != null) all.add(Criteria.where("status").is(status));
        if (role != null) all.add(Criteria.where("role").is(role));
        Query filter = Query.query(new Criteria().andOperator(all));
        long total = mongo.count(filter, User.class);
        List<AdminUserRow> items = mongo.find(Query.of(filter).with(PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"))), User.class)
            .stream().map(AdminUserRow::from).toList();
        return new AdminPage<>(items, safePage, safeSize, total, (int) Math.ceil((double) total / safeSize));
    }

    /** Méthode suspend : exécute cette opération métier. */
    public AdminUserRow suspend(String adminId, String targetId) {
        User user = user(targetId);
        if (targetId.equals(adminId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "You can't suspend your own account.");
        if (user.getRole() == Role.ADMIN) throw new ResponseStatusException(HttpStatus.CONFLICT, "Administrator accounts can't be suspended here.");
        if (user.getStatus() == AccountStatus.DELETED) throw new ResponseStatusException(HttpStatus.CONFLICT, "This account was deleted.");
        if (user.getStatus() == AccountStatus.ACTIVE) {
            user.suspend(); users.save(user);
            history.record(adminId, AdminAction.Type.SUSPEND_MEMBER, "MEMBER", targetId, "Suspended " + user.getName() + " (@" + user.getUsername() + ")");
        }
        return AdminUserRow.from(user);
    }

    /** Méthode reactivate : exécute cette opération métier. */
    public AdminUserRow reactivate(String adminId, String targetId) {
        User user = user(targetId);
        if (user.getStatus() == AccountStatus.DELETED) throw new ResponseStatusException(HttpStatus.CONFLICT, "This account was deleted.");
        if (user.getStatus() != AccountStatus.ACTIVE) {
            user.reactivate(); users.save(user);
            history.record(adminId, AdminAction.Type.REACTIVATE_MEMBER, "MEMBER", targetId, "Reactivated " + user.getName() + " (@" + user.getUsername() + ")");
        }
        return AdminUserRow.from(user);
    }

    // ---- ideas ----

    /** status: ACTIVE (visible) or HIDDEN; without it both are listed. Drafts and deleted ideas are not moderated here. */
    public AdminPage<AdminPostRow> searchPosts(String text, String category, PostStatus status, int page, int size) {
        int safePage = Math.max(page, 0), safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        List<Criteria> all = new ArrayList<>();
        all.add(Criteria.where("status").in(status == null ? List.of(PostStatus.ACTIVE, PostStatus.HIDDEN) : List.of(status)));
        if (text != null && !text.isBlank()) {
            Pattern contains = Pattern.compile(Pattern.quote(text.trim().length() > 60 ? text.trim().substring(0, 60) : text.trim()), Pattern.CASE_INSENSITIVE);
            all.add(new Criteria().orOperator(Criteria.where("title").regex(contains), Criteria.where("description").regex(contains)));
        }
        if (category != null && !category.isBlank()) {
            try { all.add(Criteria.where("category").is(Category.valueOf(category.trim().toUpperCase(Locale.ROOT)))); }
            catch (IllegalArgumentException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown category."); }
        }
        Query filter = Query.query(new Criteria().andOperator(all));
        long total = mongo.count(filter, Post.class);
        List<Post> found = mongo.find(Query.of(filter).with(PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"))), Post.class);
        Map<String, String> names = new HashMap<>();
        users.findAllById(found.stream().map(Post::getUserId).distinct().toList()).forEach(u -> names.put(u.getUserId(), u.getName()));
        List<AdminPostRow> items = found.stream().map(p -> AdminPostRow.from(p, names.getOrDefault(p.getUserId(), "Unknown author"))).toList();
        return new AdminPage<>(items, safePage, safeSize, total, (int) Math.ceil((double) total / safeSize));
    }

    public AdminPostRow hide(String adminId, String postId) { return setPostStatus(adminId, postId, PostStatus.ACTIVE, PostStatus.HIDDEN, AdminAction.Type.HIDE_IDEA, "Hid idea: ", "Only a published idea can be hidden."); }

    public AdminPostRow restore(String adminId, String postId) { return setPostStatus(adminId, postId, PostStatus.HIDDEN, PostStatus.ACTIVE, AdminAction.Type.RESTORE_IDEA, "Restored idea: ", "Only a hidden idea can be restored."); }

    /** Méthode setPostStatus : exécute cette opération métier. */
    private AdminPostRow setPostStatus(String adminId, String postId, PostStatus from, PostStatus to, AdminAction.Type type, String verb, String wrongState) {
        Post post = posts.findById(postId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Idea not found."));
        if (post.getStatus() == to) return row(post);
        if (post.getStatus() != from) throw new ResponseStatusException(HttpStatus.CONFLICT, wrongState);
        mongo.updateFirst(Query.query(Criteria.where("_id").is(postId)), new Update().set("status", to), Post.class);
        history.record(adminId, type, "IDEA", postId, verb + post.getTitle());
        if (notifications != null)
            notifications.notify(post.getUserId(), null, "MODERATION", to == PostStatus.HIDDEN ? "Your idea “" + post.getTitle() + "” was hidden by the staff." : "Your idea “" + post.getTitle() + "” is visible again.", postId);
        return row(posts.findById(postId).orElse(post));
    }

    /** Méthode row : exécute cette opération métier. */
    private AdminPostRow row(Post post) {
        return AdminPostRow.from(post, users.findById(post.getUserId()).map(User::getName).orElse("Unknown author"));
    }

    private User user(String id) { return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found.")); }
}
