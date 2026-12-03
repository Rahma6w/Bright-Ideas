package com.brightideas.controller;

import com.brightideas.dto.CommentResponse;
import com.brightideas.dto.CreateCommentRequest;
import com.brightideas.security.AuthenticatedUser;
import com.brightideas.service.CommentService;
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
@RequestMapping("/api/ideas/{ideaId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /** Frontend getComments(ideaId): the latest replies, oldest first. */
    @GetMapping
    public List<CommentResponse> list(@PathVariable String ideaId, @RequestParam(defaultValue = "50") int limit) {
        return commentService.list(ideaId, limit);
    }

    /** Frontend createComment({ ideaId, body }). The author is the signed-in user. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @PathVariable String ideaId,
            @Valid @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return commentService.create(user.id(), ideaId, request.body());
    }
}
