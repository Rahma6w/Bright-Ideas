// Bright Ideas — Modèle Dart (user) reflétant les objets JSON de l'API.
import 'json.dart';

/// Mirrors the Java record UserSummary: what other people see next to an idea or a reply.
class UserSummary {
  const UserSummary({
    required this.userId,
    required this.name,
    required this.username,
    this.avatarUrl,
    this.bio = '',
    this.reputation = 0,
  });

  final String userId;
  final String name;
  final String username;
  final String? avatarUrl;
  final String bio;
  final int reputation;

  factory UserSummary.fromJson(Map<String, dynamic> json) => UserSummary(
        userId: json['userId'] as String? ?? '',
        name: json['name'] as String? ?? '',
        username: json['username'] as String? ?? '',
        avatarUrl: json['avatarUrl'] as String?,
        bio: json['bio'] as String? ?? '',
        reputation: (json['reputation'] as num?)?.toInt() ?? 0,
      );
}

/// Mirrors the Java record UserResponse: the signed-in member's own account.
class AppUser {
  const AppUser({
    required this.userId,
    required this.name,
    required this.username,
    required this.email,
    required this.role,
    this.bio = '',
    this.location = '',
    this.avatarUrl,
    this.badges = const [],
    this.credits = 0,
    this.reputation = 0,
  });

  final String userId;
  final String name;
  final String username;
  final String email;
  final String role;
  final String bio;
  final String location;
  final String? avatarUrl;
  final List<String> badges;
  final int credits;
  final int reputation;

  factory AppUser.fromJson(Map<String, dynamic> json) => AppUser(
        userId: json['userId'] as String? ?? '',
        name: json['name'] as String? ?? '',
        username: json['username'] as String? ?? '',
        email: json['email'] as String? ?? '',
        role: json['role'] as String? ?? 'USER',
        bio: json['bio'] as String? ?? '',
        location: json['location'] as String? ?? '',
        avatarUrl: json['avatarUrl'] as String?,
        badges: stringList(json['badges']),
        credits: (json['credits'] as num?)?.toInt() ?? 0,
        reputation: (json['reputation'] as num?)?.toInt() ?? 0,
      );

  /// The same member with a new Sparks balance (after a purchase or a gift).
  AppUser withCredits(int newCredits) => AppUser(
        userId: userId,
        name: name,
        username: username,
        email: email,
        role: role,
        bio: bio,
        location: location,
        avatarUrl: avatarUrl,
        badges: badges,
        credits: newCredits,
        reputation: reputation,
      );

  UserSummary toSummary() => UserSummary(
        userId: userId,
        name: name,
        username: username,
        avatarUrl: avatarUrl,
        bio: bio,
        reputation: reputation,
      );
}

/// Mirrors the Java record AuthResponse, returned by /auth/login and /auth/register.
class AuthResponse {
  const AuthResponse({required this.token, required this.user});
  final String token;
  final AppUser user;

  factory AuthResponse.fromJson(Map<String, dynamic> json) => AuthResponse(
        token: json['token'] as String,
        user: AppUser.fromJson(json['user'] as Map<String, dynamic>),
      );
}
