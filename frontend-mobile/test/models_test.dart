// Bright Ideas — Tests Flutter (models_test) vérifiant le comportement mobile.
import 'package:bright_ideas_mobile/models/post.dart';
import 'package:flutter_test/flutter_test.dart';

/// The same field names as the Java record PostResponse / FeedPage.
const feedJson = {
  'items': [
    {
      'postId': '65f0c0ffee',
      'title': 'A park bench that brings people together',
      'description': 'What if public seating could become a place to share stories?',
      'category': 'TECH',
      'visibility': 'PUBLIC',
      'status': 'ACTIVE',
      'mediaUrls': ['/assets/images/park-bench.jpg', '/uploads/doc.pdf'],
      'communityReactionEnabled': true,
      'createdAt': '2026-12-17T08:00:00Z',
      'publishedAt': '2026-12-17T09:00:00Z',
      'userId': 'u1',
      'authorName': 'Alex Morgan',
      'author': {'userId': 'u1', 'name': 'Alex Morgan', 'username': 'alex', 'avatarUrl': '/assets/avatars/alex-morgan.jpg', 'bio': '', 'reputation': 12},
      'reactions': {'fire': 7, 'ice': 1},
      'replyCount': 3,
      'viewerReaction': 'FIRE',
      'saved': true,
    }
  ],
  'total': 9,
  'hasMore': true,
};

void main() {
  test('FeedPage.fromJson reads what the backend sends', () {
    final page = FeedPage.fromJson(feedJson);
    expect(page.total, 9);
    expect(page.hasMore, isTrue);
    final post = page.items.single;
    expect(post.postId, '65f0c0ffee');
    expect(post.author.name, 'Alex Morgan');
    expect(post.reactions.fire, 7);
    expect(post.replyCount, 3);
    expect(post.viewerReaction, 'FIRE');
    expect(post.saved, isTrue);
    expect(post.publishedAt.toUtc(), DateTime.utc(2026, 12, 17, 9));
  });

  test('coverImage skips attachments that are not pictures', () {
    final post = FeedPage.fromJson(feedJson).items.single;
    expect(post.coverImage, '/assets/images/park-bench.jpg');
  });

  test('a guest has no viewerReaction and nothing saved', () {
    final json = Map<String, dynamic>.from((feedJson['items']! as List).single as Map)
      ..['viewerReaction'] = null
      ..['saved'] = false;
    final post = Post.fromJson(json);
    expect(post.viewerReaction, isNull);
    expect(post.saved, isFalse);
  });
}
