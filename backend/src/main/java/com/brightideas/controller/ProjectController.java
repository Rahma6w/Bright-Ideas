package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static com.brightideas.controller.CurrentUser.userId;

@RestController @RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    public ProjectController(ProjectService projectService) { this.projectService = projectService; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request, @AuthenticationPrincipal Jwt jwt) { return projectService.create(request, userId(jwt)); }
    @DeleteMapping("/{projectId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String projectId, @AuthenticationPrincipal Jwt jwt) { projectService.delete(projectId, userId(jwt)); }
}
