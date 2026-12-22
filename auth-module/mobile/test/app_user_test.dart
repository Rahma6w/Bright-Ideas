import 'package:bright_ideas/data/models/app_user.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('reads a member sent by the backend', () {
    final user = AppUser.fromJson({
      'id': '65f1',
      'fullName': 'Test Member',
      'email': 'member@example.com',
      'role': 'MEMBER',
    });
    expect(user.isGuest, isFalse);
    expect(user.fullName, 'Test Member');
  });

  test('reads a guest, who has no id, name or email', () {
    final user = AppUser.fromJson({'id': null, 'fullName': null, 'email': null, 'role': 'GUEST'});
    expect(user.isGuest, isTrue);
    expect(user.email, isNull);
  });
}
