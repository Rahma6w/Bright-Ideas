package com.brightideas.service;

/* Bright Ideas — Service métier (AdminActionLog) implémentant les règles applicatives et validations. */
import com.brightideas.dto.AdminActionRow;
import com.brightideas.dto.AdminPage;
import com.brightideas.entity.AdminAction;
import com.brightideas.entity.User;
import com.brightideas.repository.AdminActionRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The staff history: every moderation action is written here, and the dashboard reads it back. */
@Service
/** Définition de class AdminActionLog. */
public class AdminActionLog {
    private final AdminActionRepository actions; private final UserRepository users; private final MongoTemplate mongo;

    public AdminActionLog(AdminActionRepository actions, UserRepository users, MongoTemplate mongo) {
        this.actions = actions; this.users = users; this.mongo = mongo;
    }

    /** Méthode record : exécute cette opération métier. */
    public void record(String adminId, AdminAction.Type type, String targetType, String targetId, String summary) {
        actions.save(new AdminAction(adminId, type, targetType, targetId, summary));
    }

    /** Newest first. {@code type} (optional) keeps one kind of action. */
    public AdminPage<AdminActionRow> history(String type, int page, int size) {
        int safePage = Math.max(page, 0), safeSize = Math.min(Math.max(size, 1), 50);
        Query filter = new Query();
        if (type != null && !type.isBlank()) {
            try { filter.addCriteria(Criteria.where("type").is(AdminAction.Type.valueOf(type.trim().toUpperCase()))); }
            catch (IllegalArgumentException ignored) { /* unknown type: no filter */ }
        }
        long total = mongo.count(filter, AdminAction.class);
        List<AdminAction> found = mongo.find(Query.of(filter).with(PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"))), AdminAction.class);
        Map<String, String> names = new HashMap<>();
        users.findAllById(found.stream().map(AdminAction::getAdminId).distinct().toList()).forEach((User u) -> names.put(u.getUserId(), u.getName()));
        return new AdminPage<>(found.stream().map(a -> AdminActionRow.from(a, names.getOrDefault(a.getAdminId(), "Unknown"))).toList(),
            safePage, safeSize, total, (int) Math.ceil((double) total / safeSize));
    }
}
