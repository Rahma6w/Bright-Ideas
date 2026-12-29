// Bright Ideas — Tests Flutter (interaction_test) vérifiant le comportement mobile.
import 'dart:convert';

import 'package:bright_ideas_mobile/models/post.dart';
import 'package:bright_ideas_mobile/services/api_client.dart';
import 'package:bright_ideas_mobile/services/bright_ideas_api.dart';
import 'package:bright_ideas_mobile/services/token_store.dart';
import 'package:bright_ideas_mobile/state/saved_controller.dart';
import 'package:bright_ideas_mobile/state/session_controller.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

import 'models_test.dart' show feedJson;

http.Response reply(Object body, [int status = 200]) =>
    http.Response(jsonEncode(body), status, headers: {'content-type': 'application/json'});

const userJson = {
  'userId': 'u9',
  'name': 'Mobile Tester',
  'username': 'mobile.tester',
  'email': 'mobile.tester@example.test',
  'role': 'USER',
  'badges': <String>[],
  'credits': 0,
  'reputation': 0,
};

BrightIdeasApi apiWith(MockClient client, TokenStore tokens) =>
    BrightIdeasApi(ApiClient(baseUrl: 'http://api.test/api', tokens: tokens, client: client));

void main() {
  final post = FeedPage.fromJson(feedJson).items.single;

  test('copyWith changes only what it is given', () {
    final changed = post.copyWith(saved: false, replyCount: 4, reactions: const ReactionCounts(fire: 8, ice: 1));
    expect(changed.saved, isFalse);
    expect(changed.replyCount, 4);
    expect(changed.reactions.fire, 8);
    expect(changed.title, post.title);
    expect(changed.viewerReaction, 'FIRE');
  });

  test('copyWith can clear the reaction (the same button pressed again)', () {
    expect(post.copyWith(clearViewerReaction: true).viewerReaction, isNull);
  });

  test('the Saved list follows save and unsave from anywhere', () {
    final saved = SavedController(apiWith(MockClient((request) async => reply([])), MemoryTokenStore()));
    saved.loaded = true;

    saved.apply(post.copyWith(saved: true));
    expect(saved.items.map((item) => item.postId), [post.postId]);

    saved.apply(post.copyWith(saved: false));
    expect(saved.items, isEmpty);
  });

  test('the test member is signed in automatically, and created if it does not exist', () async {
    final calls = <String>[];
    final tokens = MemoryTokenStore();
    final client = MockClient((request) async {
      calls.add('${request.method} ${request.url.path}');
      if (request.url.path.endsWith('/auth/login')) return reply({'message': 'Incorrect email or password.', 'errors': {}}, 401);
      if (request.url.path.endsWith('/auth/register')) return reply({'token': 'jwt-1', 'user': userJson}, 201);
      return reply({'message': 'not found', 'errors': {}}, 404);
    });
    final session = SessionController(apiWith(client, tokens), tokens);

    await session.restore();

    expect(session.isSignedIn, isTrue);
    expect(session.isTestAccount, isTrue);
    expect(calls, ['POST /api/auth/login', 'POST /api/auth/register']);
    expect(await tokens.read(), 'jwt-1');
  });

  test('an existing test member only signs in', () async {
    final calls = <String>[];
    final tokens = MemoryTokenStore();
    final client = MockClient((request) async {
      calls.add('${request.method} ${request.url.path}');
      return reply({'token': 'jwt-2', 'user': userJson});
    });
    final session = SessionController(apiWith(client, tokens), tokens);

    await session.restore();

    expect(calls, ['POST /api/auth/login']);
    expect(session.user?.username, 'mobile.tester');
  });

  test('after the person signs out, no automatic sign-in happens again', () async {
    final tokens = MemoryTokenStore();
    final client = MockClient((request) async => reply({'token': 'jwt-3', 'user': userJson}));
    final session = SessionController(apiWith(client, tokens), tokens);
    await session.restore();

    await session.signOut();

    expect(await session.ensureSignedIn(), isFalse);
  });
}
