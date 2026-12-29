package com.brightideas.service;

/* Bright Ideas — Service métier (NotificationService) implémentant les règles applicatives et validations. */
import com.brightideas.dto.NotificationItem;
import com.brightideas.entity.Notification;
import com.brightideas.repository.NotificationRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import java.util.List;

/** Saves a notification and pushes it live to the member's open tabs. */
@Service
/** Définition de class NotificationService. */
public class NotificationService {
    private final NotificationRepository notifications; private final UserRepository users; private final MessageStream stream; private final MongoTemplate mongo;

    public NotificationService(NotificationRepository notifications, UserRepository users, MessageStream stream, MongoTemplate mongo) {
        this.notifications = notifications; this.users = users; this.stream = stream; this.mongo = mongo;
    }

    /** Never breaks the action that caused it: a failed notification is simply skipped. */
    public void notify(String userId, String actorId, String type, String text, String postId) {
        try {
            if (userId == null || userId.equals(actorId)) return; // nobody is notified about their own actions
            String actorName = actorId == null ? null : users.findById(actorId).map(u -> u.getName()).orElse(null);
            Notification saved = notifications.save(new Notification(userId, actorId, actorName, type, text, postId));
            stream.publishEvent(userId, "notification", NotificationItem.from(saved));
        } catch (RuntimeException ignored) {
            // the like, reply or gift itself already succeeded
        }
    }

    /** Méthode list : exécute cette opération métier. */
    public List<NotificationItem> list(String userId) {
        return notifications.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, 50)).stream().map(NotificationItem::from).toList();
    }

    public long unread(String userId) { return notifications.countByUserIdAndReadFalse(userId); }

    /** Unread notifications of one kind, e.g. BADGE (the counter next to "Reputation & badges"). */
    public long unreadOfType(String userId, String type) { return notifications.countByUserIdAndTypeAndReadFalse(userId, type); }

    /** Méthode markTypeRead : exécute cette opération métier. */
    public void markTypeRead(String userId, String type) {
        mongo.updateMulti(Query.query(Criteria.where("userId").is(userId).and("type").is(type).and("read").is(false)), new Update().set("read", true), Notification.class);
    }

    /** Méthode markAllRead : exécute cette opération métier. */
    public void markAllRead(String userId) {
        mongo.updateMulti(Query.query(Criteria.where("userId").is(userId).and("read").is(false)), new Update().set("read", true), Notification.class);
    }

    /** Méthode markRead : exécute cette opération métier. */
    public void markRead(String userId, String notificationId) {
        mongo.updateFirst(Query.query(Criteria.where("_id").is(notificationId).and("userId").is(userId)), new Update().set("read", true), Notification.class);
    }
}
