import '../data/auth_repository.dart';
import '../data/models/app_user.dart';

/// Garde l'utilisateur courant (membre ou invité) pendant que l'application tourne.
class AuthController {
  AuthController(this._repository);

  final AuthRepository _repository;

  AppUser? _user;

  AppUser? get user => _user;

  /// Au démarrage : le cookie enregistré ouvre-t-il encore une session ?
  Future<AppUser?> restoreSession() async {
    _user = await _repository.currentUser();
    return _user;
  }

  Future<void> signIn({required String email, required String password}) async {
    _user = await _repository.login(email: email, password: password);
  }

  Future<void> enterAsGuest() async {
    _user = await _repository.enterAsGuest();
  }

  Future<void> signOut() async {
    await _repository.logout();
    _user = null;
  }
}
