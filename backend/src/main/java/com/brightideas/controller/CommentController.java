package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (CommentController) exposant les endpoints HTTP de ce module. */
import com.brightideas.dto.*;
import com.brightideas.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.brightideas.controller.CurrentUser.userId;

@RestController @RequestMapping("/api/posts/{postId}/comments")
/** Définition de class CommentController. */
public class CommentController {
    private final CommentService commentService;
    public CommentController(CommentService commentService) { this.commentService = commentService; }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping
    public List<CommentResponse> list(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return commentService.list(postId, userId(jwt)); }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable String postId, @Valid @RequestBody CommentRequest request, @AuthenticationPrincipal Jwt jwt) { return commentService.add(postId, request.body(), userId(jwt)); }
}
