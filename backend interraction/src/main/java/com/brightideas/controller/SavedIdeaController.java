package com.brightideas.controller;

import com.brightideas.security.AuthenticatedUser;
import com.brightideas.service.SavedIdeaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Save / unsave button. The list lives at GET /api/me/saved. */
@RestController
@RequestMapping("/api/ideas/{ideaId}/save")
public class SavedIdeaController {

    private final SavedIdeaService savedIdeaService;

    public SavedIdeaController(SavedIdeaService savedIdeaService) {
        this.savedIdeaService = savedIdeaService;
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable String ideaId, @AuthenticationPrincipal AuthenticatedUser user) {
        savedIdeaService.save(user.id(), ideaId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(@PathVariable String ideaId, @AuthenticationPrincipal AuthenticatedUser user) {
        savedIdeaService.unsave(user.id(), ideaId);
    }
}
