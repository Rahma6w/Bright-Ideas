package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static com.brightideas.controller.CurrentUser.userId;

/**
 * Sprint 1 - Contrôleur REST du Workbench (portfolio de projets réalisés sur le profil).
 */
@RestController @RequestMapping("/api/projects")
/** Définition de class ProjectController. */
public class ProjectController {
    private final ProjectService projectService;
    public ProjectController(ProjectService projectService) { this.projectService = projectService; }
    /** Ajoute un nouveau projet sur le Workbench du membre connecté. */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request, @AuthenticationPrincipal Jwt jwt) { return projectService.create(request, userId(jwt)); }
    /** Supprime un projet du Workbench (réservé à son propriétaire). */
    @DeleteMapping("/{projectId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String projectId, @AuthenticationPrincipal Jwt jwt) { projectService.delete(projectId, userId(jwt)); }
}
