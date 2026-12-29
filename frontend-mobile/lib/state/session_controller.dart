// Bright Ideas — Contrôleur d'état Provider (session_controller) pour la session mobile.
import 'package:flutter/foundation.dart';

import '../config/dev_account.dart';
import '../models/user.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../services/token_store.dart';

/// Who is using the app: a signed-in member, or a guest (no token). Guests can read public ideas.
/// In development ([DevAccount.enabled]) the app signs in as a test member by itself.
class SessionController extends ChangeNotifier {
  SessionController(this._api, this._tokens);

  final BrightIdeasApi _api;
  final TokenStore _tokens;

  AppUser? user;
  bool isRestoring = true;

  /// Why the automatic test sign-in failed, if it did.
  String? autoSignInProblem;

  bool _signedOutByChoice = false;

  bool get isSignedIn => user != null;

  /// Keeps the balance shown in the app in step with the server (after a purchase or a gift).
  void updateCredits(int balance) {
    final current = user;
    if (current == null) return;
    user = current.withCredits(balance);
    notifyListeners();
  }

  /// Reads the member's account again (after editing the profile or earning badges).
  Future<void> reload() async {
    try {
      user = await _api.me();
      notifyListeners();
    } on ApiException {
      // Keep what we have.
    }
  }

  bool get isTestAccount => user?.email == DevAccount.email;

  /// On launch: use the saved token if there is one, otherwise sign in as the test member.
  Future<void> restore() async {
    try {
      if (await _tokens.read() != null) user = await _api.me();
    } on ApiException {
      // An invalid token was already cleared by the ApiClient; an unreachable server keeps the token for later.
    }
    if (user == null) await _autoSignIn();
    isRestoring = false;
    notifyListeners();
  }

  /// Before an action that needs a member (react, save, reply). Returns false if there is still nobody.
  Future<bool> ensureSignedIn() async {
    if (user == null) await _autoSignIn();
    return user != null;
  }

  // Méthode signIn : traite cette action ou construit l'interface.
  Future<void> signIn({required String email, required String password}) async {
    final auth = await _api.login(email: email, password: password);
    await _startSession(auth);
  }

  Future<void> register({
    required String name,
    required String username,
    required String email,
    required String password,
  }) async {
    final auth = await _api.register(name: name, username: username, email: email, password: password);
    await _startSession(auth);
  }

  // Méthode signOut : traite cette action ou construit l'interface.
  Future<void> signOut() async {
    _signedOutByChoice = true;
    await _tokens.clear();
    user = null;
    notifyListeners();
  }

  /// Wired to ApiClient.onUnauthorized.
  void handleExpiredToken() {
    user = null;
    notifyListeners();
  }

  /// Signs in as the test member, creating it the first time. Never throws.
  Future<void> _autoSignIn() async {
    if (!DevAccount.enabled || _signedOutByChoice) return;
    autoSignInProblem = null;
    try {
      await signIn(email: DevAccount.email, password: DevAccount.password);
    } on ApiException catch (loginError) {
      if (loginError.isUnreachable) {
        autoSignInProblem = loginError.message;
        return;
      }
      try {
        await register(
          name: DevAccount.name,
          username: DevAccount.username,
          email: DevAccount.email,
          password: DevAccount.password,
        );
      } on ApiException catch (registerError) {
        autoSignInProblem = 'The test account could not be created: ${registerError.message}';
      }
    }
  }

  // Méthode _startSession : traite cette action ou construit l'interface.
  Future<void> _startSession(AuthResponse auth) async {
    _signedOutByChoice = false;
    await _tokens.save(auth.token);
    user = auth.user;
    notifyListeners();
  }
}
