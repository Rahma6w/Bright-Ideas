/// Plain Dart copies of the JSON sent by the Spring Boot API (PostResponse and friends).

DateTime? _date(dynamic value) => value is String ? DateTime.tryParse(value) : null;
String _text(dynamic value) => value is String ? value : '';
int _number(dynamic value) => value is num ? value.toInt() : 0;
List<String> _strings(dynamic value) =>
    value is List ? value.map((item) => item.toString()).toList() : <String>[];

/// UserSummary: the author shown next to an idea.
class UserSummary {
  UserSummary({required this.userId, required this.name, required this.username, this.avatarUrl});
  final String userId;
  final String name;
  final String username;
  final String? avatarUrl;

  factory UserSummary.fromJson(Map<String, dynamic> json) => UserSummary(
        userId: _text(json['userId']),
        name: _text(json['name']),
        username: _text(json['username']),
        avatarUrl: json['avatarUrl'] as String?,
      );
}

/// PostResponse: one idea, as returned after create / update.
class Post {
  Post({
    required this.postId,
    required this.title,
    required this.description,
    required this.category,
    required this.visibility,
    required this.status,
    required this.mediaUrls,
    required this.communityReactionEnabled,
    required this.createdAt,
    required this.author,
  });

  final String postId;
  final String title;
  final String description;
  final String category; // TECH, COMMUNITY, EDUCATION, ENVIRONMENT, HEALTH, ART_CULTURE, BUSINESS, OTHER
  final String visibility; // PUBLIC or PRIVATE
  final String status; // DRAFT, ACTIVE, HIDDEN, DELETED
  final List<String> mediaUrls;
  final bool communityReactionEnabled;
  final DateTime? createdAt;
  final UserSummary author;

  factory Post.fromJson(Map<String, dynamic> json) => Post(
        postId: _text(json['postId']),
        title: _text(json['title']),
        description: _text(json['description']),
        category: _text(json['category']),
        visibility: _text(json['visibility']),
        status: _text(json['status']),
        mediaUrls: _strings(json['mediaUrls']),
        communityReactionEnabled: json['communityReactionEnabled'] as bool? ?? true,
        createdAt: _date(json['createdAt']),
        author: UserSummary.fromJson((json['author'] as Map<String, dynamic>?) ?? <String, dynamic>{}),
      );
}
