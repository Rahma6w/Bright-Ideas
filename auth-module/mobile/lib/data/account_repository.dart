import 'api_client.dart';

/// Opérations sur son propre compte.
class AccountRepository {
  const AccountRepository(this._api);

  final ApiClient _api;

  /// Supprime le compte connecté. Le serveur vérifie le mot de passe et le mot de confirmation,
  /// supprime le compte et ferme la session. Ensuite, le cookie du téléphone est effacé aussi.
  /// Si le serveur refuse (mot de passe faux...), une ApiException est lancée et le cookie est gardé.
  Future<void> deleteAccount({required String password, required String confirmation}) async {
    await _api.post(
      '/api/account/delete',
      body: {'password': password, 'confirmation': confirmation},
    );
    await _api.clearSession();
  }
}
