package com.brightideas.dto;

/* Bright Ideas — DTO (ConversationResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Conversation;
import java.time.Instant;
import java.util.List;

/**
 * One row of the inbox, seen from one member. In a one-to-one conversation {@code other} is the person on the other side;
 * in a group, {@code group} is true, {@code title} is the group name and {@code members} lists everybody.
 */
public record ConversationResponse(String conversationId, UserSummary other, String lastMessage, String lastSenderId, Instant lastMessageAt, int unreadCount,
                                   boolean group, String title, List<UserSummary> members) {
    /** Méthode from : exécute cette opération métier. */
    public static ConversationResponse from(Conversation conversation, String viewerId, UserSummary other) {
        return new ConversationResponse(conversation.getConversationId(), other, conversation.getLastMessagePreview(), conversation.getLastSenderId(),
            Times.instant(conversation.getLastMessageAt()), conversation.unreadFor(viewerId), false, null, List.of());
    }

    /** Méthode fromGroup : exécute cette opération métier. */
    public static ConversationResponse fromGroup(Conversation conversation, String viewerId, List<UserSummary> members) {
        return new ConversationResponse(conversation.getConversationId(), null, conversation.getLastMessagePreview(), conversation.getLastSenderId(),
            Times.instant(conversation.getLastMessageAt()), conversation.unreadFor(viewerId), true, conversation.getTitle(), members);
    }
}
