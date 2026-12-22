import 'package:bright_ideas/data/admin_repository.dart';
import 'package:bright_ideas/data/api_client.dart';
import 'package:flutter_test/flutter_test.dart';

import 'fake_api_admin.dart';

Map<String, dynamic> userJson(String id, {String status = 'ACTIVE'}) => {
      'id': id,
      'fullName': 'User $id',
      'email': '$id@example.com',
      'role': 'MEMBER',
      'status': status,
    };

void main() {
  group('publicationsPath', () {
    test('always sends the page and the size', () {
      expect(AdminRepository.publicationsPath(), '/api/admin/publications?page=0&size=20');
    });

    test('adds each filter only when it is filled in', () {
      expect(
        AdminRepository.publicationsPath(query: ' bench ', category: 'Community', status: 'HIDDEN', page: 1),
        '/api/admin/publications?query=bench&category=Community&status=HIDDEN&page=1&size=20',
      );
      expect(AdminRepository.publicationsPath(category: '', status: ''), '/api/admin/publications?page=0&size=20');
    });
  });

  group('usersPath', () {
    test('always sends the page and the size', () {
      expect(AdminRepository.usersPath(), '/api/admin/users?page=0&size=20');
    });

    test('adds the search text and the status only when they are filled in', () {
      expect(
        AdminRepository.usersPath(query: '  jean ', status: 'SUSPENDED', role: 'MEMBER', page: 2),
        '/api/admin/users?query=jean&status=SUSPENDED&role=MEMBER&page=2&size=20',
      );
      expect(AdminRepository.usersPath(query: '   ', status: '', role: ''), '/api/admin/users?page=0&size=20');
    });

    test('encodes special characters', () {
      expect(AdminRepository.usersPath(query: 'a&b=c'), contains('query=a%26b%3Dc'));
    });
  });

  group('AdminRepository', () {
    late FakeApi api;
    late AdminRepository repository;

    setUp(() {
      api = FakeApi();
      repository = AdminRepository(api);
    });

    test('lists users with GET and reads the page', () async {
      api.getResponses['/api/admin/users?query=jean&page=0&size=20'] = {
        'items': [userJson('1')],
        'page': 0,
        'totalPages': 1,
        'totalItems': 1,
      };
      final page = await repository.listUsers(query: 'jean');
      expect(page.items.single.fullName, 'User 1');
      expect(api.calls, ['GET /api/admin/users?query=jean&page=0&size=20']);
    });

    test('reads one user with GET', () async {
      api.getResponses['/api/admin/users/42'] = userJson('42');
      final user = await repository.getUser('42');
      expect(user.id, '42');
    });

    test('suspends with POST and returns the updated account', () async {
      api.postResponses['/api/admin/users/42/suspend'] = userJson('42', status: 'SUSPENDED');
      final user = await repository.suspend('42');
      expect(user.isSuspended, isTrue);
      expect(api.calls, ['POST /api/admin/users/42/suspend']);
    });

    test('reactivates with POST', () async {
      api.postResponses['/api/admin/users/42/reactivate'] = userJson('42');
      final user = await repository.reactivate('42');
      expect(user.isSuspended, isFalse);
    });

    test('passes the server error on', () async {
      api.getError = const ApiException('User not found.', statusCode: 404);
      expect(
        () => repository.getUser('nope'),
        throwsA(isA<ApiException>().having((e) => e.statusCode, 'statusCode', 404)),
      );
    });

    test('lists publications with their filters', () async {
      api.getResponses['/api/admin/publications?query=bench&category=Community&status=HIDDEN&page=0&size=20'] = {
        'items': [
          {'id': '1', 'title': 'A park bench', 'hidden': true},
        ],
        'page': 0,
        'totalPages': 1,
        'totalItems': 1,
      };
      final page = await repository.listPublications(query: 'bench', category: 'Community', status: 'HIDDEN');
      expect(page.items.single.title, 'A park bench');
    });

    test('reads the categories, one publication, and moderates with POST', () async {
      api.getResponses['/api/admin/publications/categories'] = ['Community', 'Tech'];
      api.getResponses['/api/admin/publications/7'] = {'id': '7', 'title': 'T', 'hidden': false};
      api.postResponses['/api/admin/publications/7/hide'] = {'id': '7', 'title': 'T', 'hidden': true};
      api.postResponses['/api/admin/publications/7/restore'] = {'id': '7', 'title': 'T', 'hidden': false};

      expect(await repository.categories(), ['Community', 'Tech']);
      expect((await repository.getPublication('7')).hidden, isFalse);
      expect((await repository.hidePublication('7')).hidden, isTrue);
      expect((await repository.restorePublication('7')).hidden, isFalse);
      expect(api.calls.where((c) => c.startsWith('POST')), [
        'POST /api/admin/publications/7/hide',
        'POST /api/admin/publications/7/restore',
      ]);
    });

    test('refuses an unexpected categories response', () async {
      api.getResponses['/api/admin/publications/categories'] = 'nope';
      expect(() => repository.categories(), throwsA(isA<ApiException>()));
    });

    test('refuses an unexpected response', () async {
      api.getResponses['/api/admin/users/42'] = 'not json';
      expect(() => repository.getUser('42'), throwsA(isA<ApiException>()));
    });
  });
}
