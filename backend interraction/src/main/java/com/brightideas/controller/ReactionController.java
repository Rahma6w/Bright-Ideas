package com.brightideas.controller;

import com.brightideas.dto.IdeaResponse;
import com.brightideas.dto.ReactionRequest;
import com.brightideas.security.AuthenticatedUser;
import com.brightideas.service.ReactionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Both calls return the updated idea, so the client can replace its copy. */
@RestController
@RequestMapping("/api/ideas/{ideaId}/reaction")
public class ReactionController {

    private final ReactionService reactionService;

    public ReactionController(ReactionService reactionService) {
        this.reactionService = reactionService;
    }

    /** Sets or switches the reaction: { "type": "fire" | "ice" }. */
    @PutMapping
    public IdeaResponse react(
            @PathVariable String ideaId,
            @Valid @RequestBody ReactionRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return reactionService.react(user.id(), ideaId, request.type());
    }

    /** Removes the reaction (pressing the active button again). */
    @DeleteMapping
    public IdeaResponse remove(@PathVariable String ideaId, @AuthenticationPrincipal AuthenticatedUser user) {
        return reactionService.removeReaction(user.id(), ideaId);
    }
}
