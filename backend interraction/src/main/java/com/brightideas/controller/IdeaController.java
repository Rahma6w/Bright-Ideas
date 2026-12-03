package com.brightideas.controller;

import com.brightideas.dto.CreateIdeaRequest;
import com.brightideas.dto.FeedResponse;
import com.brightideas.dto.IdeaResponse;
import com.brightideas.entity.Category;
import com.brightideas.exception.BadRequestException;
import com.brightideas.security.AuthenticatedUser;
import com.brightideas.service.FeedSort;
import com.brightideas.service.IdeaService;
import com.brightideas.service.TimeRange;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ideas")
public class IdeaController {

    private static final String ALL_CATEGORIES = "All";

    private final IdeaService ideaService;

    public IdeaController(IdeaService ideaService) {
        this.ideaService = ideaService;
    }

    /** Frontend getFeedPage({ sort, timeRange, category, search, offset, limit }). Defaults match the frontend. */
    @GetMapping("/feed")
    public FeedResponse feed(
            @RequestParam(defaultValue = "hot") String sort,
            @RequestParam(defaultValue = "week") String timeRange,
            @RequestParam(defaultValue = ALL_CATEGORIES) String category,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "4") int limit,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ideaService.feed(
                FeedSort.fromId(sort),
                TimeRange.fromId(timeRange),
                parseCategory(category),
                search,
                offset,
                limit,
                Viewer.idOf(user));
    }

    /** Frontend getIdeasByIds(ids): GET /api/ideas?ids=a,b,c */
    @GetMapping(params = "ids")
    public List<IdeaResponse> byIds(@RequestParam List<String> ids, @AuthenticationPrincipal AuthenticatedUser user) {
        return ideaService.getByIds(ids, Viewer.idOf(user));
    }

    @GetMapping("/{ideaId}")
    public IdeaResponse get(@PathVariable String ideaId, @AuthenticationPrincipal AuthenticatedUser user) {
        return ideaService.getById(ideaId, Viewer.idOf(user));
    }

    /** "Share an idea". */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IdeaResponse create(
            @Valid @RequestBody CreateIdeaRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        return ideaService.create(user.id(), request);
    }

    private static Category parseCategory(String value) {
        if (ALL_CATEGORIES.equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return Category.fromLabel(value);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown category: " + value);
        }
    }
}
