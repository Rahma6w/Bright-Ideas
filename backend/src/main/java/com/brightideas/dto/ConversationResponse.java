package com.brightideas.dto;

import com.brightideas.entity.Conversation;
import java.time.Instant;

/** One row of the inbox, seen from one member: {@code other} is the person on the other side. */
public record ConversationResponse(String conversationId, UserSummary other, String lastMessage, String lastSenderId, Instant lastMessageAt, int unreadCount) {
    public static ConversationResponse from(Conversation conversation, String viewerId, UserSummary other) {
        return new ConversationResponse(conversation.getConversationId(), other, conversation.getLastMessagePreview(), conversation.getLastSenderId(),
            Times.instant(conversation.getLastMessageAt()), conversation.unreadFor(viewerId));
    }
}
