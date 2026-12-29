package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (ReactionController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.*;
import com.brightideas.service.ReactionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static com.brightideas.controller.CurrentUser.userId;

@RestController @RequestMapping("/api/posts/{postId}/reaction")
/** Définition de class ReactionController. */
public class ReactionController {
    private final ReactionService reactionService;
    public ReactionController(ReactionService reactionService) { this.reactionService = reactionService; }
    /** Endpoint HTTP (@PutMapping) traitant cette requête REST. */
    @PutMapping
    public PostResponse react(@PathVariable String postId, @Valid @RequestBody ReactionRequest request, @AuthenticationPrincipal Jwt jwt) { return reactionService.react(postId, request.type(), userId(jwt)); }
    /** Endpoint HTTP (@DeleteMapping) traitant cette requête REST. */
    @DeleteMapping
    public PostResponse remove(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return reactionService.remove(postId, userId(jwt)); }
}
