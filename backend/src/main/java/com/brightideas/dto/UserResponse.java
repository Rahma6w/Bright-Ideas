package com.brightideas.dto;

/* Bright Ideas — DTO (UserResponse) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.Role;
import com.brightideas.entity.User;
import java.time.Instant;
import java.util.List;

/** The signed-in user's own account. Includes private fields such as the e-mail. */
public record UserResponse(String userId, String name, String username, String email, Role role, String bio, String location,
    String avatarUrl, List<String> badges, List<String> displayedBadges, int credits, int reputation, Instant createdAt) {
    /** Méthode from : exécute cette opération métier. */
    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getUsername(), user.getEmail(), user.getRole(), user.getBio(),
            user.getLocation(), user.getAvatarUrl(), List.copyOf(user.getBadges()), List.copyOf(user.getDisplayedBadges()), user.getCredits(), user.getReputation(), Times.instant(user.getCreatedAt()));
    }
}
