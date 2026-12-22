import 'package:bright_ideas/data/models/admin_publication.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('reads a visible publication sent by the backend', () {
    final item = AdminPublication.fromJson({
      'id': '65f1',
      'title': 'A park bench',
      'description': 'Brings people together',
      'category': 'Community',
      'visibility': 'PUBLIC',
      'authorId': 'u1',
      'authorName': 'Alex Morgan',
      'createdAt': '2026-12-02T10:00:00Z',
      'updatedAt': '2026-12-02T11:00:00Z',
      'hidden': false,
      'hiddenAt': null,
    });
    expect(item.title, 'A park bench');
    expect(item.authorName, 'Alex Morgan');
    expect(item.hidden, isFalse);
    expect(item.hiddenAt, isNull);
    expect(item.createdAt, DateTime.utc(2026, 12, 2, 10));
  });

  test('reads a hidden publication whose author account no longer exists', () {
    final item = AdminPublication.fromJson({
      'id': '65f2',
      'title': 'Spam',
      'authorId': 'u9',
      'authorName': null,
      'hidden': true,
      'hiddenAt': '2026-12-10T09:00:00Z',
    });
    expect(item.hidden, isTrue);
    expect(item.authorName, isNull);
    expect(item.hiddenAt, DateTime.utc(2026, 12, 10, 9));
    expect(item.description, isNull);
  });

  test('a page knows whether more pages follow', () {
    AdminPublicationPage page(int number, int total) => AdminPublicationPage.fromJson({
          'items': <Map<String, dynamic>>[],
          'page': number,
          'totalPages': total,
          'totalItems': 41,
        });
    expect(page(0, 3).hasMore, isTrue);
    expect(page(2, 3).hasMore, isFalse);
  });

  test('a page reads its publications', () {
    final page = AdminPublicationPage.fromJson({
      'items': [
        {'id': '1', 'title': 'A', 'hidden': false},
        {'id': '2', 'title': 'B', 'hidden': true},
      ],
      'page': 0,
      'totalPages': 1,
      'totalItems': 2,
    });
    expect(page.items.map((p) => p.title), ['A', 'B']);
    expect(page.items.last.hidden, isTrue);
  });
}
