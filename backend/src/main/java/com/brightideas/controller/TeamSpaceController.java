package com.brightideas.controller;

import com.brightideas.dto.*;
import com.brightideas.service.TeamSpaceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static com.brightideas.controller.CurrentUser.userId;

/** Team spaces. Signed-in members only (SecurityConfig: anyRequest().authenticated()); the service checks team membership. */
@RestController @RequestMapping("/api/teams")
public class TeamSpaceController {
    private final TeamSpaceService teams;
    public TeamSpaceController(TeamSpaceService teams) { this.teams = teams; }

    @GetMapping
    public List<TeamSummary> mine(@AuthenticationPrincipal Jwt jwt) { return teams.teams(userId(jwt)); }

    @PostMapping("/{postId}/reopen") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reopen(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { teams.reopen(postId, userId(jwt)); }

    @DeleteMapping("/{postId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSpace(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { teams.deleteSpace(postId, userId(jwt)); }

    @GetMapping("/{postId}")
    public TeamSpaceResponse space(@PathVariable String postId, @AuthenticationPrincipal Jwt jwt) { return teams.space(postId, userId(jwt)); }

    @PostMapping("/{postId}/items") @ResponseStatus(HttpStatus.CREATED)
    public TeamItemResponse add(@PathVariable String postId, @Valid @RequestBody TeamItemRequest request, @AuthenticationPrincipal Jwt jwt) {
        return teams.add(postId, userId(jwt), request);
    }

    @PatchMapping("/{postId}/items/{itemId}")
    public TeamItemResponse edit(@PathVariable String postId, @PathVariable String itemId, @Valid @RequestBody TeamItemRequest request, @AuthenticationPrincipal Jwt jwt) {
        return teams.edit(postId, itemId, userId(jwt), request);
    }

    @DeleteMapping("/{postId}/items/{itemId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String postId, @PathVariable String itemId, @AuthenticationPrincipal Jwt jwt) { teams.delete(postId, itemId, userId(jwt)); }

    @PutMapping("/{postId}/note") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void saveNote(@PathVariable String postId, @Valid @RequestBody TeamNoteRequest request, @AuthenticationPrincipal Jwt jwt) {
        teams.saveNote(postId, userId(jwt), request.content());
    }
}
