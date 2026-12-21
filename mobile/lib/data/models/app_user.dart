/// Utilisateur renvoyé par le backend (jamais de mot de passe).
/// Un invité a le rôle GUEST et ni identifiant, ni nom, ni e-mail.
class AppUser {
  const AppUser({required this.role, this.id, this.fullName, this.email});

  factory AppUser.fromJson(Map<String, dynamic> json) {
    return AppUser(
      id: json['id']?.toString(),
      fullName: json['fullName'] as String?,
      email: json['email'] as String?,
      role: json['role'] as String? ?? 'GUEST',
    );
  }

  final String? id;
  final String? fullName;
  final String? email;
  final String role;

  bool get isGuest => role == 'GUEST';
}
