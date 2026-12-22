package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.brightideas.controller.CurrentUser.userId;

@RestController @RequestMapping("/api/users")
public class UserController {
    private final ProfileService profileService; private final ProjectService projectService; private final BadgeService badgeService;
    public UserController(ProfileService profileService, ProjectService projectService, BadgeService badgeService) {
        this.profileService = profileService; this.projectService = projectService; this.badgeService = badgeService;
    }
    @PutMapping("/me")
    public UserResponse update(@Valid @RequestBody ProfileRequest request, @AuthenticationPrincipal Jwt jwt) { return profileService.update(userId(jwt), request); }
    @PutMapping("/me/badges/display")
    public List<BadgeProgressResponse> displayBadges(@Valid @RequestBody DisplayBadgesRequest request, @AuthenticationPrincipal Jwt jwt) {
        return badgeService.setDisplayed(userId(jwt), request);
    }
    @GetMapping("/me/badges")
    public List<BadgeProgressResponse> badges(@AuthenticationPrincipal Jwt jwt) { return badgeService.getProgress(userId(jwt)); }
    @GetMapping("/{userId}")
    public ProfileResponse profile(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.profile(id, userId(jwt)); }
    @GetMapping("/{userId}/posts")
    public List<PostResponse> posts(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.posts(id, userId(jwt)); }
    @GetMapping("/{userId}/comments")
    public List<CommentResponse> comments(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.comments(id, userId(jwt)); }
    @GetMapping("/{userId}/supporting")
    public List<PostResponse> supporting(@PathVariable("userId") String id, @AuthenticationPrincipal Jwt jwt) { return profileService.supporting(id, userId(jwt)); }
    @GetMapping("/{userId}/projects")
    public List<ProjectResponse> projects(@PathVariable("userId") String id) { return projectService.list(id); }
}
