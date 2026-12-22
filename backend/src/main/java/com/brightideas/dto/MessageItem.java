package com.brightideas.dto;

import com.brightideas.entity.Message;
import java.time.Instant;

public record MessageItem(String messageId, String conversationId, String senderId, String body, Instant createdAt) {
    public static MessageItem from(Message message) {
        return new MessageItem(message.getMessageId(), message.getConversationId(), message.getSenderId(), message.getBody(), Times.instant(message.getCreatedAt()));
    }
}
