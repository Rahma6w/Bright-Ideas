package com.brightideas.controller;

import com.brightideas.dto.ReportSubmissionRequest;
import com.brightideas.service.ReportSubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static com.brightideas.controller.CurrentUser.userId;

/**
 * Sprint 2 - Contrôleur REST de soumission des signalements par les membres
 * (signalement d'une idée ou d'un profil utilisateur).
 */
@RestController
@RequestMapping("/api")
/** Définition de class ReportSubmissionController. */
public class ReportSubmissionController {
    private final ReportSubmissionService reportSubmissionService;

    public ReportSubmissionController(ReportSubmissionService reportSubmissionService) {
        this.reportSubmissionService = reportSubmissionService;
    }

    /** Enregistre un signalement sur une idée publiée (HTTP 201). */
    @PostMapping("/posts/{postId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void reportPost(
        @PathVariable String postId,
        @Valid @RequestBody ReportSubmissionRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        reportSubmissionService.reportPost(postId, request, userId(jwt));
    }

    /** Enregistre un signalement sur le profil d'un autre membre (HTTP 201). */
    @PostMapping("/users/{profileId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void reportProfile(
        @PathVariable String profileId,
        @Valid @RequestBody ReportSubmissionRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        reportSubmissionService.reportProfile(profileId, request, userId(jwt));
    }
}
