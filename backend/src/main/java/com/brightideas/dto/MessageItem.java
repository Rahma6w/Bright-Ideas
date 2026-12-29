package com.brightideas.dto;

/* Bright Ideas — DTO (MessageItem) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Message;
import java.time.Instant;

/** Définition de record MessageItem. */
public record MessageItem(String messageId, String conversationId, String senderId, String body, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static MessageItem from(Message message) {
        return new MessageItem(message.getMessageId(), message.getConversationId(), message.getSenderId(), message.getBody(), Times.instant(message.getCreatedAt()));
    }
}
