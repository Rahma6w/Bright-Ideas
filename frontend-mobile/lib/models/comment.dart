// Bright Ideas — Modèle Dart (comment) reflétant les objets JSON de l'API.
import 'json.dart';
import 'user.dart';

/// Mirrors the Java record CommentResponse (a reply to an idea).
class Comment {
  const Comment({
    required this.commentId,
    required this.postId,
    required this.body,
    required this.createdAt,
    required this.author,
  });

  final String commentId;
  final String postId;
  final String body;
  final DateTime createdAt;
  final UserSummary author;

  factory Comment.fromJson(Map<String, dynamic> json) => Comment(
        commentId: json['commentId'] as String? ?? '',
        postId: json['postId'] as String? ?? '',
        body: json['body'] as String? ?? '',
        createdAt: parseDate(json['createdAt']),
        author: UserSummary.fromJson((json['author'] as Map<String, dynamic>?) ?? const {}),
      );
}
