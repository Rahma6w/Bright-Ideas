package com.brightideas.dto;

import com.brightideas.entity.AdminAction;
import java.time.Instant;

public record AdminActionRow(String actionId, String type, String targetType, String targetId, String summary, String adminName, Instant createdAt) {
    public static AdminActionRow from(AdminAction action, String adminName) {
        return new AdminActionRow(action.getActionId(), action.getType().name(), action.getTargetType(), action.getTargetId(), action.getSummary(),
            adminName, Times.instant(action.getCreatedAt()));
    }
}
