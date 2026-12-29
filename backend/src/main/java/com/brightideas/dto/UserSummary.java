package com.brightideas.dto;

/* Bright Ideas — DTO (UserSummary) définissant le contrat d'échange JSON de l'API REST. */
import com.brightideas.entity.User;

/** What other people see next to an idea or a reply. */
public record UserSummary(String userId, String name, String username, String avatarUrl, String bio, int reputation) {
    /** Méthode from : exécute cette opération métier. */
    public static UserSummary from(User user) {
        return new UserSummary(user.getUserId(), user.getName(), user.getUsername(), user.getAvatarUrl(), user.getBio(), user.getReputation());
    }
}
