// Bright Ideas — Modèle Dart (post) reflétant les objets JSON de l'API.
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
    this.gifts = const {},
    this.boost = 0,
    this.status = 'ACTIVE',
    this.visibility = 'PUBLIC',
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

  /// Gifts the idea received: gift type ("STAR") -> how many. [boost] is what they add to its feed ranking.
  final Map<String, int> gifts;
  final int boost;

  /// DRAFT, ACTIVE or HIDDEN, and PUBLIC or PRIVATE: needed to list and edit your own ideas.
  final String status;
  final String visibility;

  /// Enough gift boost to be shown as "Trending" (an Aurora is worth 20). Same number as the web app.
  static const trendingBoost = 20;
  bool get isTrending => boost >= trendingBoost;

  Post copyWith({
    ReactionCounts? reactions,
    String? viewerReaction,
    bool clearViewerReaction = false,
    int? replyCount,
    bool? saved,
    Map<String, int>? gifts,
    int? boost,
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
        gifts: gifts ?? this.gifts,
        boost: boost ?? this.boost,
        status: status,
        visibility: visibility,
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
        gifts: _giftCounts(json['gifts']),
        boost: (json['boost'] as num?)?.toInt() ?? 0,
        status: json['status'] as String? ?? 'ACTIVE',
        visibility: json['visibility'] as String? ?? 'PUBLIC',
      );

  static Map<String, int> _giftCounts(Object? value) => value is Map
      ? {for (final entry in value.entries) entry.key.toString(): (entry.value as num?)?.toInt() ?? 0}
      : const {};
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
