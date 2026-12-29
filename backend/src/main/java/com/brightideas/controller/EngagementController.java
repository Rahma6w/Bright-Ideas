package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (EngagementController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.NotificationItem;
import com.brightideas.dto.PersonRow;
import com.brightideas.service.EngagementService;
import com.brightideas.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

import static com.brightideas.controller.CurrentUser.userId;

/** The lists behind the like and gift counters, and the member's notifications. */
@RestController @RequestMapping("/api")
/** Définition de class EngagementController. */
public class EngagementController {
    private final EngagementService engagement; private final NotificationService notifications;
    public EngagementController(EngagementService engagement, NotificationService notifications) { this.engagement = engagement; this.notifications = notifications; }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/posts/{postId}/reactions")
    public List<PersonRow> reactors(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return engagement.reactors(postId, userId(jwt)); }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/posts/{postId}/gift-givers")
    public List<PersonRow> givers(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return engagement.giftGivers(postId, userId(jwt)); }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/notifications")
    public List<NotificationItem> notifications(@AuthenticationPrincipal Jwt jwt) { return notifications.list(userId(jwt)); }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/notifications/unread-count")
    /** Méthode unread : exécute cette opération métier. */
    public Map<String, Long> unread(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("count", notifications.unread(userId(jwt)), "badges", notifications.unreadOfType(userId(jwt), "BADGE"));
    }
    /** Opening "Reputation & badges" clears the new-badge counter. */
    @PostMapping("/notifications/read-badges") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readBadges(@AuthenticationPrincipal Jwt jwt) { notifications.markTypeRead(userId(jwt), "BADGE"); }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/notifications/read-all") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(@AuthenticationPrincipal Jwt jwt) { notifications.markAllRead(userId(jwt)); }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/notifications/{id}/read") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) { notifications.markRead(userId(jwt), id); }
}
