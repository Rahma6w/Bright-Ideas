package com.brightideas.service;

import com.brightideas.dto.ConversationResponse;
import com.brightideas.dto.MessageItem;
import com.brightideas.dto.UserSummary;
import com.brightideas.entity.AccountStatus;
import com.brightideas.entity.Conversation;
import com.brightideas.entity.Message;
import com.brightideas.entity.User;
import com.brightideas.repository.ConversationRepository;
import com.brightideas.repository.MessageRepository;
import com.brightideas.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Pattern;

/** Private one-to-one messages between members. The signed-in member always comes from the token. */
@Service
public class MessagingService {
    static final int DEFAULT_PAGE = 50, MAX_PAGE = 100, PREVIEW_LENGTH = 120;
    private final ConversationRepository conversations; private final MessageRepository messages;
    private final UserRepository users; private final UserService userService; private final MongoTemplate mongo;
    private final RateLimiter rateLimiter;

    public MessagingService(ConversationRepository conversations, MessageRepository messages, UserRepository users,
                            UserService userService, MongoTemplate mongo, RateLimiter rateLimiter) {
        this.conversations = conversations; this.messages = messages; this.users = users;
        this.userService = userService; this.mongo = mongo; this.rateLimiter = rateLimiter;
    }

    /** The inbox: newest conversation first. */
    public List<ConversationResponse> inbox(String userId) {
        userService.getActiveUser(userId);
        List<Conversation> list = conversations.findByParticipantIdsOrderByLastMessageAtDesc(userId);
        Map<String, UserSummary> people = userService.summaries(list.stream().map(c -> c.otherParticipant(userId)).toList());
        return list.stream().map(c -> ConversationResponse.from(c, userId, people.get(c.otherParticipant(userId)))).toList();
    }

    /** Opens the conversation with another member, creating it the first time. */
    public ConversationResponse open(String userId, String otherUserId) {
        userService.getActiveUser(userId);
        if (userId.equals(otherUserId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot write to yourself.");
        User other = users.findById(otherUserId).filter(u -> u.getStatus() == AccountStatus.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This member could not be found."));
        String key = Conversation.pairKey(userId, otherUserId);
        Conversation conversation = conversations.findByPairKey(key).orElse(null);
        if (conversation == null) {
            try { conversation = conversations.save(new Conversation(userId, otherUserId)); }
            catch (DuplicateKeyException ex) {
                // Both members opened it at the same moment: the unique index kept one, so read it.
                conversation = conversations.findByPairKey(key).orElseThrow(() -> ex);
            }
        }
        return ConversationResponse.from(conversation, userId, UserSummary.from(other));
    }

    /**
     * Messages of one conversation, oldest first. {@code since} returns what arrived from that moment on (for refreshing),
     * {@code before} returns an older page, and with neither you get the latest page.
     */
    public List<MessageItem> messages(String conversationId, String userId, Instant since, Instant before, Integer limit) {
        requireMember(conversationId, userId);
        int size = limit == null ? DEFAULT_PAGE : Math.max(1, Math.min(limit, MAX_PAGE));
        if (since != null) {
            return messages.findByConversationIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscMessageIdAsc(conversationId, toLocal(since))
                .stream().map(MessageItem::from).toList();
        }
        PageRequest page = PageRequest.of(0, size);
        List<Message> newestFirst = before != null
            ? messages.findByConversationIdAndCreatedAtLessThanOrderByCreatedAtDescMessageIdDesc(conversationId, toLocal(before), page)
            : messages.findByConversationIdOrderByCreatedAtDescMessageIdDesc(conversationId, page);
        List<MessageItem> items = new ArrayList<>(newestFirst.stream().map(MessageItem::from).toList());
        Collections.reverse(items);
        return items;
    }

    public MessageItem send(String conversationId, String userId, String body) {
        userService.getActiveUser(userId);
        rateLimiter.check("message:" + userId, 300);
        Conversation conversation = requireMember(conversationId, userId);
        String recipientId = conversation.otherParticipant(userId);
        if (users.findById(recipientId).filter(u -> u.getStatus() == AccountStatus.ACTIVE).isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This member can no longer receive messages.");
        String text = body.trim();
        if (text.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write a message first.");
        Message message = messages.save(new Message(conversationId, userId, text));
        // One atomic update: two people writing at once cannot overwrite each other's unread counter.
        mongo.updateFirst(Query.query(Criteria.where("_id").is(conversationId)),
            new Update().set("lastMessagePreview", preview(text)).set("lastSenderId", userId)
                .set("lastMessageAt", message.getCreatedAt()).inc("unread." + recipientId, 1), Conversation.class);
        return MessageItem.from(message);
    }

    public void markRead(String conversationId, String userId) {
        requireMember(conversationId, userId);
        mongo.updateFirst(Query.query(Criteria.where("_id").is(conversationId)), new Update().set("unread." + userId, 0), Conversation.class);
    }

    public int unreadTotal(String userId) {
        return conversations.findByParticipantIdsOrderByLastMessageAtDesc(userId).stream().mapToInt(c -> c.unreadFor(userId)).sum();
    }

    /** Other active members whose name or username starts with the search, to start a conversation with. */
    public List<UserSummary> contacts(String userId, String search) {
        userService.getActiveUser(userId);
        String text = search == null ? "" : search.trim();
        Criteria criteria = Criteria.where("status").is(AccountStatus.ACTIVE).and("_id").ne(userId);
        if (!text.isEmpty()) {
            Pattern starts = Pattern.compile("^" + Pattern.quote(text.length() > 40 ? text.substring(0, 40) : text), Pattern.CASE_INSENSITIVE);
            criteria = new Criteria().andOperator(criteria, new Criteria().orOperator(Criteria.where("name").regex(starts), Criteria.where("username").regex(starts)));
        }
        return mongo.find(Query.query(criteria).limit(20), User.class).stream().map(UserSummary::from).toList();
    }

    private Conversation requireMember(String conversationId, String userId) {
        // The same answer for "does not exist" and "not yours", so ids cannot be probed.
        return conversations.findById(conversationId).filter(c -> c.includes(userId))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found."));
    }
    private static String preview(String text) {
        String flat = text.replaceAll("\\s+", " ");
        return flat.length() <= PREVIEW_LENGTH ? flat : flat.substring(0, PREVIEW_LENGTH - 1) + "…";
    }
    private static LocalDateTime toLocal(Instant instant) { return LocalDateTime.ofInstant(instant, ZoneId.systemDefault()); }
}
