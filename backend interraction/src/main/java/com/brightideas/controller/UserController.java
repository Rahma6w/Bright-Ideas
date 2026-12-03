package com.brightideas.controller;

import com.brightideas.dto.CurrentUserResponse;
import com.brightideas.dto.IdeaResponse;
import com.brightideas.dto.UserResponse;
import com.brightideas.security.AuthenticatedUser;
import com.brightideas.service.SavedIdeaService;
import com.brightideas.service.UserService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;
    private final SavedIdeaService savedIdeaService;

    public UserController(UserService userService, SavedIdeaService savedIdeaService) {
        this.userService = userService;
        this.savedIdeaService = savedIdeaService;
    }

    /** Frontend getCurrentUser(): includes credits. */
    @GetMapping("/api/me")
    public CurrentUserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return userService.getCurrent(user.id());
    }

    /** Saved & favourites page, most recently saved first. */
    @GetMapping("/api/me/saved")
    public List<IdeaResponse> saved(@AuthenticationPrincipal AuthenticatedUser user) {
        return savedIdeaService.list(user.id());
    }

    /** Frontend getTopContributors(). */
    @GetMapping("/api/users/top-contributors")
    public List<UserResponse> topContributors(@RequestParam(defaultValue = "3") int limit) {
        return userService.topContributors(limit);
    }

    /** Frontend getUserProfile(id). */
    @GetMapping("/api/users/{userId}")
    public UserResponse profile(@PathVariable String userId) {
        return userService.getProfile(userId);
    }
}
