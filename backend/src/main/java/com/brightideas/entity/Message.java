package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (Message) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Document("messages")
@CompoundIndex(name = "conversation_time", def = "{ 'conversationId': 1, 'createdAt': -1 }")
/** Définition de class Message. */
public class Message {
    @Id
    private String messageId;
    private String conversationId;
    private String senderId;
    private String body;
    /** Kept to the millisecond, the precision MongoDB stores, so "since" queries compare exactly. */
    private LocalDateTime createdAt;

    protected Message() {}
    public Message(String conversationId, String senderId, String body) {
        this.conversationId = conversationId; this.senderId = senderId; this.body = body;
        this.createdAt = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
    }
    public String getMessageId() { return messageId; }
    public String getConversationId() { return conversationId; }
    public String getSenderId() { return senderId; }
    public String getBody() { return body; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
