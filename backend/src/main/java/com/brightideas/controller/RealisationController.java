package com.brightideas.controller;

import com.brightideas.dto.RealisationRequest;
import com.brightideas.dto.RealisationResponse;
import com.brightideas.service.RealisationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import static com.brightideas.controller.CurrentUser.userId;

/** Signed-in members only (SecurityConfig: anyRequest().authenticated()). */
@RestController @RequestMapping("/api/posts/{postId}/realisation")
public class RealisationController {
    private final RealisationService realisations;
    public RealisationController(RealisationService realisations) { this.realisations = realisations; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public RealisationResponse start(@PathVariable String postId, @Valid @RequestBody RealisationRequest request, @AuthenticationPrincipal Jwt jwt) {
        return realisations.start(postId, userId(jwt), request.memberIds());
    }
    @GetMapping
    public RealisationResponse get(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return realisations.get(postId, userId(jwt)); }
    @PostMapping("/complete")
    public RealisationResponse complete(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return realisations.complete(postId, userId(jwt)); }
}
