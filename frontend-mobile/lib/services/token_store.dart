// Bright Ideas — Service réseau Flutter (token_store) communiquant avec l'API REST.
import 'package:shared_preferences/shared_preferences.dart';

/// Keeps the JWT between launches. Same key name as the web app.
abstract class TokenStore {
  Future<String?> read();
  Future<void> save(String token);
  Future<void> clear();
}

// Classe PreferencesTokenStore : gère l'affichage ou la logique associée.
class PreferencesTokenStore implements TokenStore {
  static const String _key = 'brightIdeasToken';
  String? _memory; // used if the device blocks storage

  @override
  // Méthode read : traite cette action ou construit l'interface.
  Future<String?> read() async {
    try {
      final preferences = await SharedPreferences.getInstance();
      return preferences.getString(_key) ?? _memory;
    } catch (_) {
      return _memory;
    }
  }

  @override
  // Méthode save : traite cette action ou construit l'interface.
  Future<void> save(String token) async {
    _memory = token;
    try {
      final preferences = await SharedPreferences.getInstance();
      await preferences.setString(_key, token);
    } catch (_) {
      // The session lasts until the app is closed.
    }
  }

  @override
  // Méthode clear : traite cette action ou construit l'interface.
  Future<void> clear() async {
    _memory = null;
    try {
      final preferences = await SharedPreferences.getInstance();
      await preferences.remove(_key);
    } catch (_) {
      // Nothing stored.
    }
  }
}

/// For tests.
class MemoryTokenStore implements TokenStore {
  MemoryTokenStore([this._token]);
  String? _token;

  @override
  Future<String?> read() async => _token;

  @override
  Future<void> save(String token) async => _token = token;

  @override
  Future<void> clear() async => _token = null;
}
