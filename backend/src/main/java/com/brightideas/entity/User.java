package com.brightideas.entity;

/* Bright Ideas — Entité / Énumération MongoDB (User) modélisant les données persistées. */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document("users")
/** Définition de class User. */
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
    /** Badges the member chose to show on their profile (at most 3). Empty = show every earned badge. */
    private List<String> displayedBadges = new ArrayList<>();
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
    /** Méthode updateProfile : exécute cette opération métier. */
    public void updateProfile(String name, String bio, String location, String avatarUrl) {
        this.name = name; this.bio = bio; this.location = location; this.avatarUrl = avatarUrl; this.updatedAt = LocalDateTime.now();
    }
    /** Méthode changePassword : exécute cette opération métier. */
    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash; this.credentialsVersion++; this.updatedAt = LocalDateTime.now();
    }
    /** Méthode grantDemoStanding : exécute cette opération métier. */
    public void grantDemoStanding(List<String> badges, int credits, int reputation, LocalDateTime joinedAt) {
        this.badges = new ArrayList<>(badges); this.credits = credits; this.reputation = reputation; this.createdAt = joinedAt;
    }
    /** Staff approved a badge request. */
    public void addBadge(String badge) {
        this.badges = new ArrayList<>(this.badges);
        if (!this.badges.contains(badge)) this.badges.add(badge);
        this.updatedAt = LocalDateTime.now();
    }
    /** Méthode removeBadge : exécute cette opération métier. */
    public void removeBadge(String badge) {
        this.badges = new ArrayList<>(this.badges);
        this.badges.remove(badge);
        this.updatedAt = LocalDateTime.now();
    }
    /** Méthode chooseDisplayedBadges : exécute cette opération métier. */
    public void chooseDisplayedBadges(List<String> names) {
        this.displayedBadges = new ArrayList<>(names);
        this.updatedAt = LocalDateTime.now();
    }
    /** What the profile shows: the badges the member picked, or all earned badges if they picked none. */
    public List<String> shownBadges() {
        if (displayedBadges == null || displayedBadges.isEmpty()) return List.copyOf(badges);
        return badges.stream().filter(displayedBadges::contains).toList();
    }
    /** Staff suspend a member: tokens stop working because the token check requires an ACTIVE account. */
    public void suspend() { this.status = AccountStatus.SUSPENDED; this.updatedAt = LocalDateTime.now(); }
    public void reactivate() { this.status = AccountStatus.ACTIVE; this.updatedAt = LocalDateTime.now(); }
    /** The member deleted their own account: personal data is erased, the row stays so old comments and gifts keep a valid author. */
    public void anonymise(String unusablePasswordHash) {
        this.name = "Deleted member"; this.username = "deleted-" + userId; this.email = userId + "@deleted.invalid";
        this.passwordHash = unusablePasswordHash; this.bio = ""; this.location = ""; this.avatarUrl = null;
        this.badges = new ArrayList<>(); this.displayedBadges = new ArrayList<>();
        this.status = AccountStatus.DELETED; this.credentialsVersion++; this.updatedAt = LocalDateTime.now();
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
    public List<String> getDisplayedBadges() { return displayedBadges == null ? List.of() : displayedBadges; }
    public int getCredits() { return credits; }
    public int getReputation() { return reputation; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
