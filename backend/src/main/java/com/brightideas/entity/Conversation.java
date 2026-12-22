package com.brightideas.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A private conversation between exactly two members. One pair of members has one conversation. */
@Document("conversations")
public class Conversation {
    @Id
    private String conversationId;
    /** The two member ids. */
    @Indexed private List<String> participantIds;
    /** "smallerId:largerId". The unique index stops two conversations being created for the same pair. */
    @Indexed(unique = true) private String pairKey;
    private String lastMessagePreview = "";
    private String lastSenderId;
    @Indexed private LocalDateTime lastMessageAt;
    /** Unread messages per member id. Updated with atomic increments, see MessagingService. */
    private Map<String, Integer> unread = new HashMap<>();
    private LocalDateTime createdAt;

    protected Conversation() {}
    public Conversation(String firstUserId, String secondUserId) {
        boolean ordered = firstUserId.compareTo(secondUserId) <= 0;
        String low = ordered ? firstUserId : secondUserId, high = ordered ? secondUserId : firstUserId;
        this.participantIds = List.of(low, high);
        this.pairKey = pairKey(low, high);
        this.createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        this.lastMessageAt = this.createdAt;
    }

    public static String pairKey(String firstUserId, String secondUserId) {
        return firstUserId.compareTo(secondUserId) <= 0 ? firstUserId + ":" + secondUserId : secondUserId + ":" + firstUserId;
    }
    public String otherParticipant(String userId) { return participantIds.get(0).equals(userId) ? participantIds.get(1) : participantIds.get(0); }
    public boolean includes(String userId) { return participantIds.contains(userId); }
    public int unreadFor(String userId) { return unread == null ? 0 : unread.getOrDefault(userId, 0); }

    public String getConversationId() { return conversationId; }
    public List<String> getParticipantIds() { return participantIds; }
    public String getLastMessagePreview() { return lastMessagePreview; }
    public String getLastSenderId() { return lastSenderId; }
    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
