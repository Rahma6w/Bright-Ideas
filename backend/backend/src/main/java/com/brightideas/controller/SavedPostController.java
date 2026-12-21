package com.brightideas.controller;

import com.brightideas.dto.PostResponse;
import com.brightideas.service.SavedPostService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.brightideas.controller.CurrentUser.userId;

@RestController @RequestMapping("/api")
public class SavedPostController {
    private final SavedPostService savedPostService;
    public SavedPostController(SavedPostService savedPostService) { this.savedPostService = savedPostService; }
    @GetMapping("/saved")
    public List<PostResponse> list(@AuthenticationPrincipal Jwt jwt) { return savedPostService.list(userId(jwt)); }
    @PutMapping("/posts/{postId}/save") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { savedPostService.save(postId, userId(jwt)); }
    @DeleteMapping("/posts/{postId}/save") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { savedPostService.unsave(postId, userId(jwt)); }
}
