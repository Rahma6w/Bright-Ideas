package com.brightideas.dto;

import java.time.Instant;
import java.util.List;

/** Everything one team space shows: its members, whiteboard and task cards, and the shared notes. */
public record TeamSpaceResponse(String postId, String title, String status, String conversationId, String ownerId,
                                List<UserSummary> members, List<TeamItemResponse> items, String note, Instant noteUpdatedAt) { }
