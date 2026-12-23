package com.brightideas.dto;

import com.brightideas.entity.TeamItem;
import java.time.Instant;

public record TeamItemResponse(String itemId, String kind, String text, String color, int x, int y, String column, String createdBy, Instant createdAt) {
    public static TeamItemResponse from(TeamItem item) {
        return new TeamItemResponse(item.getItemId(), item.getKind(), item.getText(), item.getColor(), item.getX(), item.getY(),
            item.getColumn(), item.getCreatedBy(), Times.instant(item.getCreatedAt()));
    }
}
