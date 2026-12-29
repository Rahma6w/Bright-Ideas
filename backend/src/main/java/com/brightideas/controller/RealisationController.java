package com.brightideas.controller;

/* Bright Ideas — Contrôleur REST (RealisationController) exposant les endpoints HTTP de ce module. */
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
/** Définition de class RealisationController. */
public class RealisationController {
    private final RealisationService realisations;
    public RealisationController(RealisationService realisations) { this.realisations = realisations; }

    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    /** Méthode start : exécute cette opération métier. */
    public RealisationResponse start(@PathVariable String postId, @Valid @RequestBody RealisationRequest request, @AuthenticationPrincipal Jwt jwt) {
        return realisations.start(postId, userId(jwt), request.memberIds());
    }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping
    public RealisationResponse get(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return realisations.get(postId, userId(jwt)); }
    /** Endpoint HTTP (@PostMapping) traitant cette requête REST. */
    @PostMapping("/complete")
    public RealisationResponse complete(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return realisations.complete(postId, userId(jwt)); }
}
