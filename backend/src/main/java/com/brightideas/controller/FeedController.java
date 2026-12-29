package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (FeedController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.*;
import com.brightideas.entity.Category;
import com.brightideas.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.brightideas.controller.CurrentUser.userId;

@RestController @RequestMapping("/api")
/** Définition de class FeedController. */
public class FeedController {
    private static final List<TopicResponse> TOPICS = List.of(
        new TopicResponse("tech", "Tech & tomorrow", Category.TECH),
        new TopicResponse("neighbourhood", "Everyday neighbourhoods", Category.COMMUNITY),
        new TopicResponse("learning", "Learning together", Category.EDUCATION),
        new TopicResponse("creative", "Creative corners", Category.ART_CULTURE));

    private final FeedService feedService; private final UserService userService;
    public FeedController(FeedService feedService, UserService userService) { this.feedService = feedService; this.userService = userService; }

    /** Example: /api/feed?sort=HOT&timeRange=WEEK&category=TECH&search=bench&offset=0&limit=4 */
    @GetMapping("/feed")
    public FeedPage feed(@RequestParam(defaultValue = "HOT") FeedSort sort, @RequestParam(defaultValue = "ALL") TimeRange timeRange,
            @RequestParam(required = false) Category category, @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int offset, @RequestParam(defaultValue = "4") int limit, @AuthenticationPrincipal Jwt jwt) {
        return feedService.page(sort, timeRange, category, search, offset, limit, userId(jwt));
    }

    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/topics")
    public List<TopicResponse> topics() { return TOPICS; }

    /** The three members with the highest reputation. */
    @GetMapping("/contributors")
    public List<UserSummary> contributors() { return userService.topContributors(); }
}
