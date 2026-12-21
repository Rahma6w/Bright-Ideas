import 'api_client.dart';
import 'models/app_user.dart';

/// Une fonction par route du backend (/api/auth/...). Les écrans n'envoient jamais de requêtes eux-mêmes.
class AuthRepository {
  const AuthRepository(this._api);

  final ApiClient _api;

  /// Utilisateur de la session en cours, ou null si personne n'est connecté.
  Future<AppUser?> currentUser() async {
    try {
      return AppUser.fromJson(_asMap(await _api.get('/api/auth/me')));
    } on ApiException catch (error) {
      if (error.statusCode == 401) return null;
      rethrow;
    }
  }

  Future<AppUser> login({required String email, required String password}) async {
    final data = await _api.post('/api/auth/login', body: {'email': email, 'password': password});
    return AppUser.fromJson(_asMap(data));
  }

  Future<AppUser> enterAsGuest() async {
    return AppUser.fromJson(_asMap(await _api.post('/api/auth/guest')));
  }

  Future<void> logout() async {
    await _api.post('/api/auth/logout');
  }

  /// Renvoie le message de confirmation du serveur.
  Future<String> register({
    required String fullName,
    required String email,
    required String password,
  }) async {
    final data = await _api.post(
      '/api/auth/register',
      body: {'fullName': fullName, 'email': email, 'password': password},
    );
    return _message(data);
  }

  Future<String> requestPasswordReset(String email) async {
    return _message(await _api.post('/api/auth/forgot-password', body: {'email': email}));
  }

  Future<String> resetPassword({required String token, required String password}) async {
    final data = await _api.post(
      '/api/auth/reset-password',
      body: {'token': token, 'password': password},
    );
    return _message(data);
  }

  /// Route réservée aux membres : un invité reçoit une erreur 403.
  Future<DateTime> memberSince() async {
    final data = _asMap(await _api.get('/api/account'));
    return DateTime.parse(data['memberSince'] as String);
  }

  Map<String, dynamic> _asMap(Object? data) {
    if (data is Map<String, dynamic>) return data;
    throw const ApiException('Unexpected response from the server.');
  }

  String _message(Object? data) => _asMap(data)['message'] as String;
}
