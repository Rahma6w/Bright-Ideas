package com.brightideas.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document("users")
public class User {
    @Id
    private String userId;
    private String name;
    @Indexed(unique = true) private String username;
    @Indexed(unique = true) private String email;
    private String passwordHash;
    private Role role = Role.USER;
    private AccountStatus status = AccountStatus.ACTIVE;
    /** Raised on every password change; older tokens stop working. */
    private int credentialsVersion;
    private String bio = "";
    private String location = "";
    private String avatarUrl;
    private List<String> badges = new ArrayList<>();
    private int credits;
    /** +1 for each Fire another member gives one of this user's ideas. */
    private int reputation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    protected User() {}
    public User(String name, String username, String email, String passwordHash, Role role) {
        this.name = name; this.username = username; this.email = email; this.passwordHash = passwordHash; this.role = role;
        this.createdAt = LocalDateTime.now(); this.updatedAt = this.createdAt;
    }
    public void updateProfile(String name, String bio, String location, String avatarUrl) {
        this.name = name; this.bio = bio; this.location = location; this.avatarUrl = avatarUrl; this.updatedAt = LocalDateTime.now();
    }
    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash; this.credentialsVersion++; this.updatedAt = LocalDateTime.now();
    }
    public void grantDemoStanding(List<String> badges, int credits, int reputation, LocalDateTime joinedAt) {
        this.badges = new ArrayList<>(badges); this.credits = credits; this.reputation = reputation; this.createdAt = joinedAt;
    }
    /** Staff approved a badge request. */
    public void addBadge(String badge) {
        this.badges = new ArrayList<>(this.badges);
        if (!this.badges.contains(badge)) this.badges.add(badge);
        this.updatedAt = LocalDateTime.now();
    }
    public void removeBadge(String badge) {
        this.badges = new ArrayList<>(this.badges);
        this.badges.remove(badge);
        this.updatedAt = LocalDateTime.now();
    }
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public AccountStatus getStatus() { return status; }
    public int getCredentialsVersion() { return credentialsVersion; }
    public String getBio() { return bio; }
    public String getLocation() { return location; }
    public String getAvatarUrl() { return avatarUrl; }
    public List<String> getBadges() { return badges; }
    public int getCredits() { return credits; }
    public int getReputation() { return reputation; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
