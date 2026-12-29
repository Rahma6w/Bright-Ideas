// Bright Ideas — Tests Flutter (api_client_test) vérifiant le comportement mobile.
import 'dart:convert';

import 'package:bright_ideas_mobile/services/api_client.dart';
import 'package:bright_ideas_mobile/services/token_store.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

http.Response jsonResponse(Object body, [int status = 200]) =>
    http.Response(jsonEncode(body), status, headers: {'content-type': 'application/json'});

void main() {
  test('sends the JWT in the Authorization header', () async {
    http.BaseRequest? seen;
    final client = ApiClient(
      baseUrl: 'http://api.test/api',
      tokens: MemoryTokenStore('abc.def.ghi'),
      client: MockClient((request) async {
        seen = request;
        return jsonResponse({'items': [], 'total': 0, 'hasMore': false});
      }),
    );

    await client.get('/feed', query: {'sort': 'HOT', 'search': 'bench'});

    expect(seen!.headers['Authorization'], 'Bearer abc.def.ghi');
    expect(seen!.url.toString(), 'http://api.test/api/feed?sort=HOT&search=bench');
  });

  test('a guest request has no Authorization header', () async {
    http.BaseRequest? seen;
    final client = ApiClient(
      baseUrl: 'http://api.test/api',
      tokens: MemoryTokenStore(),
      client: MockClient((request) async {
        seen = request;
        return jsonResponse({});
      }),
    );
    await client.get('/feed');
    expect(seen!.headers.containsKey('Authorization'), isFalse);
  });

  test('a rejected token is forgotten and a public GET is retried as a guest', () async {
    final tokens = MemoryTokenStore('expired');
    var calls = 0;
    var signedOut = false;
    final client = ApiClient(
      baseUrl: 'http://api.test/api',
      tokens: tokens,
      client: MockClient((request) async {
        calls++;
        if (request.headers.containsKey('Authorization')) return jsonResponse({'message': 'Sign in again.', 'errors': {}}, 401);
        return jsonResponse({'items': [], 'total': 0, 'hasMore': false});
      }),
    )..onUnauthorized = () => signedOut = true;

    final body = await client.get('/feed') as Map<String, dynamic>;

    expect(body['total'], 0);
    expect(calls, 2);
    expect(signedOut, isTrue);
    expect(await tokens.read(), isNull);
  });

  test('field errors from the backend are kept', () async {
    final client = ApiClient(
      baseUrl: 'http://api.test/api',
      tokens: MemoryTokenStore(),
      client: MockClient((request) async => jsonResponse({
            'message': 'Please correct the highlighted fields.',
            'errors': {'email': 'This email is already registered.'},
          }, 409)),
    );

    await expectLater(
      client.post('/auth/register', body: {'email': 'a@b.c'}),
      throwsA(
        isA<ApiException>()
            .having((e) => e.statusCode, 'statusCode', 409)
            .having((e) => e.errors['email'], 'email error', 'This email is already registered.'),
      ),
    );
  });

  test('an unreachable server becomes a friendly ApiException', () async {
    final client = ApiClient(
      baseUrl: 'http://api.test/api',
      tokens: MemoryTokenStore(),
      client: MockClient((request) async => throw http.ClientException('Connection refused')),
    );

    await expectLater(client.get('/feed'), throwsA(isA<ApiException>().having((e) => e.isUnreachable, 'isUnreachable', isTrue)));
  });
}
