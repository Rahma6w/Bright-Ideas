import 'package:bright_ideas/data/models/admin_user.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('reads an active member sent by the backend', () {
    final user = AdminUser.fromJson({
      'id': '65f1',
      'fullName': 'Jean Dupont',
      'email': 'jean@example.com',
      'role': 'MEMBER',
      'status': 'ACTIVE',
      'createdAt': '2026-12-01T10:00:00Z',
      'updatedAt': '2026-12-02T10:00:00Z',
      'suspendedAt': null,
    });
    expect(user.isMember, isTrue);
    expect(user.isAdmin, isFalse);
    expect(user.isSuspended, isFalse);
    expect(user.createdAt, DateTime.utc(2026, 12, 1, 10));
    expect(user.suspendedAt, isNull);
  });

  test('reads a suspended account with its suspension date', () {
    final user = AdminUser.fromJson({
      'id': '65f2',
      'fullName': 'Marie Curie',
      'email': 'marie@example.com',
      'role': 'MEMBER',
      'status': 'SUSPENDED',
      'suspendedAt': '2026-12-19T09:00:00Z',
    });
    expect(user.isSuspended, isTrue);
    expect(user.suspendedAt, DateTime.utc(2026, 12, 19, 9));
  });

  test('reads an administrator', () {
    final user = AdminUser.fromJson({
      'id': '65f3',
      'fullName': 'Admin One',
      'email': 'admin@example.com',
      'role': 'ADMIN',
      'status': 'ACTIVE',
    });
    expect(user.isAdmin, isTrue);
    expect(user.isMember, isFalse);
  });

  test('a page knows whether more pages follow', () {
    AdminUserPage page(int number, int total) => AdminUserPage.fromJson({
          'items': <Map<String, dynamic>>[],
          'page': number,
          'totalPages': total,
          'totalItems': 41,
        });
    expect(page(0, 3).hasMore, isTrue);
    expect(page(2, 3).hasMore, isFalse);
    expect(page(0, 0).hasMore, isFalse);
  });

  test('a page reads its accounts', () {
    final page = AdminUserPage.fromJson({
      'items': [
        {'id': '1', 'fullName': 'A', 'email': 'a@example.com', 'role': 'MEMBER', 'status': 'ACTIVE'},
        {'id': '2', 'fullName': 'B', 'email': 'b@example.com', 'role': 'MEMBER', 'status': 'SUSPENDED'},
      ],
      'page': 0,
      'totalPages': 1,
      'totalItems': 2,
    });
    expect(page.items.map((u) => u.fullName), ['A', 'B']);
    expect(page.totalItems, 2);
  });
}
