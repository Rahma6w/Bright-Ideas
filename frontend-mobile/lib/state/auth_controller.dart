import 'package:flutter/foundation.dart';

import '../models/member.dart';
import '../services/api_client.dart';
import '../services/auth_api.dart';
import '../services/token_store.dart';

enum AuthStatus { starting, signedOut, signedIn }

/// Who is signed in. Register and login throw [ApiException]; screens show its field errors.
class AuthController extends ChangeNotifier {
  final ApiClient client;
  final TokenStore tokenStore;
  final AuthApi _api;

  AuthStatus status = AuthStatus.starting;
  Member? user;
  /// Set when the app could not reach the server while restoring the session (the token is kept).
  String? startError;

  AuthController({required this.client, required this.tokenStore}) : _api = AuthApi(client) {
    client.onUnauthorized = _expired;
  }

  /// Called once at start: a stored token is checked with /auth/me.
  Future<void> restore() async {
    startError = null;
    final token = await tokenStore.read();
    if (token == null) {
      status = AuthStatus.signedOut;
      notifyListeners();
      return;
    }
    status = AuthStatus.starting;
    notifyListeners();
    try {
      user = await _api.me();
      status = AuthStatus.signedIn;
    } on ApiException catch (error) {
      // A rejected token was already removed by the client; anything else can be retried.
      if (await tokenStore.read() == null) {
        status = AuthStatus.signedOut;
      } else {
        startError = error.message;
        status = AuthStatus.signedOut;
      }
    }
    notifyListeners();
  }

  Future<void> register({required String name, required String username, required String email, required String password}) async {
    final result = await _api.register(name: name, username: username, email: email, password: password);
    await _signedIn(result);
  }

  Future<void> login({required String email, required String password}) async =>
      _signedIn(await _api.login(email: email, password: password));

  Future<void> signOut() async {
    await tokenStore.save(null);
    user = null;
    status = AuthStatus.signedOut;
    notifyListeners();
  }

  Future<void> _signedIn(AuthResult result) async {
    await tokenStore.save(result.token);
    user = result.user;
    startError = null;
    status = AuthStatus.signedIn;
    notifyListeners();
  }

  void _expired() {
    user = null;
    status = AuthStatus.signedOut;
    notifyListeners();
  }
}
