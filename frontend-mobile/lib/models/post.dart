import 'json.dart';
import 'user.dart';

/// Mirrors the Java record ReactionCounts.
class ReactionCounts {
  const ReactionCounts({this.fire = 0, this.ice = 0});
  final int fire;
  final int ice;

  factory ReactionCounts.fromJson(Map<String, dynamic>? json) => ReactionCounts(
        fire: (json?['fire'] as num?)?.toInt() ?? 0,
        ice: (json?['ice'] as num?)?.toInt() ?? 0,
      );
}

/// Mirrors the Java record PostResponse. An idea is a "Post" in code, as in the backend.
class Post {
  const Post({
    required this.postId,
    required this.title,
    required this.description,
    required this.category,
    required this.mediaUrls,
    required this.publishedAt,
    required this.author,
    required this.reactions,
    required this.replyCount,
    this.viewerReaction,
    this.saved = false,
    this.communityReactionEnabled = true,
  });

  final String postId;
  final String title;
  final String description;
  final String category;
  final List<String> mediaUrls;
  final DateTime publishedAt;
  final UserSummary author;
  final ReactionCounts reactions;
  final int replyCount;

  /// "FIRE", "ICE" or null. Always null for guests.
  final String? viewerReaction;
  final bool saved;
  final bool communityReactionEnabled;

  Post copyWith({
    ReactionCounts? reactions,
    String? viewerReaction,
    bool clearViewerReaction = false,
    int? replyCount,
    bool? saved,
  }) =>
      Post(
        postId: postId,
        title: title,
        description: description,
        category: category,
        mediaUrls: mediaUrls,
        publishedAt: publishedAt,
        author: author,
        reactions: reactions ?? this.reactions,
        replyCount: replyCount ?? this.replyCount,
        viewerReaction: clearViewerReaction ? null : (viewerReaction ?? this.viewerReaction),
        saved: saved ?? this.saved,
        communityReactionEnabled: communityReactionEnabled,
      );

  static final RegExp _image = RegExp(r'\.(png|jpe?g|gif|webp|svg)$', caseSensitive: false);

  /// The first attachment that can be shown as a picture.
  String? get coverImage {
    for (final url in mediaUrls) {
      if (_image.hasMatch(url)) return url;
    }
    return null;
  }

  factory Post.fromJson(Map<String, dynamic> json) => Post(
        postId: json['postId'] as String,
        title: json['title'] as String? ?? '',
        description: json['description'] as String? ?? '',
        category: json['category'] as String? ?? 'OTHER',
        mediaUrls: stringList(json['mediaUrls']),
        publishedAt: parseDate(json['publishedAt'] ?? json['createdAt']),
        author: UserSummary.fromJson((json['author'] as Map<String, dynamic>?) ?? const {}),
        reactions: ReactionCounts.fromJson(json['reactions'] as Map<String, dynamic>?),
        replyCount: (json['replyCount'] as num?)?.toInt() ?? 0,
        viewerReaction: json['viewerReaction'] as String?,
        saved: json['saved'] as bool? ?? false,
        communityReactionEnabled: json['communityReactionEnabled'] as bool? ?? true,
      );
}

/// Mirrors the Java record FeedPage.
class FeedPage {
  const FeedPage({required this.items, required this.total, required this.hasMore});
  final List<Post> items;
  final int total;
  final bool hasMore;

  factory FeedPage.fromJson(Map<String, dynamic> json) => FeedPage(
        items: (json['items'] as List<dynamic>? ?? const [])
            .map((item) => Post.fromJson(item as Map<String, dynamic>))
            .toList(),
        total: (json['total'] as num?)?.toInt() ?? 0,
        hasMore: json['hasMore'] as bool? ?? false,
      );
}
