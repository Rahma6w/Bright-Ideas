/// A person: the signed-in account (with e-mail) or someone else's public summary (UserSummary).
class Member {
  final String userId;
  final String name;
  final String username;
  final String? email;
  final String? avatarUrl;

  const Member({required this.userId, required this.name, required this.username, this.email, this.avatarUrl});

  factory Member.fromJson(Map<String, dynamic> json) => Member(
        userId: json['userId'] as String,
        name: (json['name'] as String?) ?? '',
        username: (json['username'] as String?) ?? '',
        email: json['email'] as String?,
        avatarUrl: json['avatarUrl'] as String?,
      );
}
