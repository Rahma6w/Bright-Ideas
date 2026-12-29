package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.brightideas.controller.CurrentUser.userId;

/**
 * Sprint 1 & Sprint 2 - Contrôleur REST des profils utilisateurs, projets Workbench et badges.
 * L'identifiant de l'utilisateur connecté est toujours extrait du jeton JWT via {@code userId(jwt)}.
 */
@RestController @RequestMapping("/api/users")
/** Définition de class UserController. */
public class UserController {
    private final ProfileService profileService; private final ProjectService projectService; private final BadgeService badgeService;
    public UserController(ProfileService profileService, ProjectService projectService, BadgeService badgeService) {
        this.profileService = profileService; this.projectService = projectService; this.badgeService = badgeService;
    }
    /** Met à jour le profil de l'utilisateur connecté (nom, bio, localisation, avatar) et rafraîchit ses badges. */
    @PutMapping("/me")
    public UserResponse update(@Valid @RequestBody ProfileRequest request, @AuthenticationPrincipal Jwt jwt) { return profileService.update(userId(jwt), request); }
    /** Enregistre jusqu'à 3 badges épinglés à afficher sur le profil public du membre. */
    @PutMapping("/me/badges/display")
    /** Méthode displayBadges : exécute cette opération métier. */
    public List<BadgeProgressResponse> displayBadges(@Valid @RequestBody DisplayBadgesRequest request, @AuthenticationPrincipal Jwt jwt) {
        return badgeService.setDisplayed(userId(jwt), request);
    }
    /** Retourne la progression détaillée de tous les badges du membre connecté. */
    @GetMapping("/me/badges")
    public List<BadgeProgressResponse> badges(@AuthenticationPrincipal Jwt jwt) { return badgeService.getProgress(userId(jwt)); }
    /** Retourne le profil public et les compteurs calculés d'un membre. */
    @GetMapping("/{userId}")
    public ProfileResponse profile(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.profile(id, userId(jwt)); }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/{userId}/posts")
    public List<PostResponse> posts(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.posts(id, userId(jwt)); }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/{userId}/comments")
    public List<CommentResponse> comments(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.comments(id, userId(jwt)); }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/{userId}/supporting")
    public List<PostResponse> supporting(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.supporting(id, userId(jwt)); }
    /** Endpoint HTTP (@GetMapping) traitant cette requête REST. */
    @GetMapping("/{userId}/projects")
    public List<ProjectResponse> projects(@PathVariable("userId") String id) { return projectService.list(id); }
}
