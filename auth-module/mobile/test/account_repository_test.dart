import 'package:bright_ideas/data/account_repository.dart';
import 'package:bright_ideas/data/api_client.dart';
import 'package:flutter_test/flutter_test.dart';

import 'fake_api.dart';

void main() {
  test('sends the password and the confirmation, then forgets the session cookie', () async {
    final api = FakeApi();
    await AccountRepository(api).deleteAccount(password: 'secret-pass-1', confirmation: 'DELETE');
    expect(api.calls, ['POST /api/account/delete']);
    expect(api.bodies.single, {'password': 'secret-pass-1', 'confirmation': 'DELETE'});
    expect(api.clearSessionCalls, 1);
  });

  test('keeps the session cookie when the server refuses', () async {
    final api = FakeApi()
      ..postError = const ApiException('Please check the highlighted fields.', statusCode: 400);
    await expectLater(
      AccountRepository(api).deleteAccount(password: 'wrong', confirmation: 'DELETE'),
      throwsA(isA<ApiException>()),
    );
    expect(api.clearSessionCalls, 0);
  });
}
